$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.UTF8Encoding]::new($false)
[Console]::InputEncoding = [Text.UTF8Encoding]::new($false)
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime]
$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties,Windows.Media.Control,ContentType=WindowsRuntime]
$null = [Windows.Media.MediaPlaybackAutoRepeatMode,Windows.Media,ContentType=WindowsRuntime]
$null = [Windows.Storage.Streams.IRandomAccessStreamWithContentType,Windows.Storage.Streams,ContentType=WindowsRuntime]

$asTask = [System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.IsGenericMethod -and $_.GetParameters().Length -eq 1 -and
    $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'
} | Select-Object -First 1
function Await($op, $type) {
    $task = $asTask.MakeGenericMethod($type).Invoke($null, @($op))
    if (!$task.Wait(4000)) { throw 'Media timeout' }
    $task.Result
}

# Spotify's own volume (its slider in the Windows volume mixer), not the system volume.
$audio = $true
try {
Add-Type -TypeDefinition @'
using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.InteropServices;
namespace SoberAudio {
  [ComImport, Guid("BCDE0395-E52F-467C-8E3D-C4579291692E")] class MMDeviceEnumerator {}
  [ComImport, Guid("A95664D2-9614-4F35-A746-DE8DB63617E6"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
  interface IMMDeviceEnumerator {
    int EnumAudioEndpoints(int dataFlow, int mask, out IntPtr devices);
    [PreserveSig] int GetDefaultAudioEndpoint(int dataFlow, int role, out IMMDevice device);
  }
  [ComImport, Guid("D666063F-1587-4E43-81F1-B948E807363F"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
  interface IMMDevice {
    [PreserveSig] int Activate(ref Guid iid, int clsCtx, IntPtr p, [MarshalAs(UnmanagedType.IUnknown)] out object o);
  }
  [ComImport, Guid("77AA99A0-1BD6-484F-8BC7-2C654C9A9B6F"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
  interface IAudioSessionManager2 {
    int GetAudioSessionControl(IntPtr a, int b, out IntPtr c);
    int GetSimpleAudioVolume(IntPtr a, int b, out IntPtr c);
    [PreserveSig] int GetSessionEnumerator(out IAudioSessionEnumerator e);
  }
  [ComImport, Guid("E2F5BB11-0570-40CA-ACDD-3AA01277DEE8"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
  interface IAudioSessionEnumerator {
    [PreserveSig] int GetCount(out int n);
    [PreserveSig] int GetSession(int i, out IAudioSessionControl2 s);
  }
  [ComImport, Guid("bfb7ff88-7239-4fc9-8fa2-07c950be9c6d"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
  interface IAudioSessionControl2 {
    int GetState(out int s); int GetDisplayName(out IntPtr n); int SetDisplayName(IntPtr a, IntPtr b);
    int GetIconPath(out IntPtr p); int SetIconPath(IntPtr a, IntPtr b); int GetGroupingParam(out Guid g);
    int SetGroupingParam(IntPtr a, IntPtr b); int RegisterAudioSessionNotification(IntPtr n);
    int UnregisterAudioSessionNotification(IntPtr n); int GetSessionIdentifier(out IntPtr s);
    int GetSessionInstanceIdentifier(out IntPtr s);
    [PreserveSig] int GetProcessId(out uint pid);
  }
  [ComImport, Guid("87CE5498-68D6-44E5-9215-6DA47EF883D8"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
  interface ISimpleAudioVolume {
    [PreserveSig] int SetMasterVolume(float level, ref Guid ctx);
    [PreserveSig] int GetMasterVolume(out float level);
  }
  public static class Spotify {
    static List<ISimpleAudioVolume> Find() {
      var list = new List<ISimpleAudioVolume>();
      var pids = new HashSet<uint>();
      foreach (var p in Process.GetProcessesByName("Spotify")) pids.Add((uint)p.Id);
      if (pids.Count == 0) return list;
      var en = (IMMDeviceEnumerator)(new MMDeviceEnumerator());
      IMMDevice dev;
      if (en.GetDefaultAudioEndpoint(0, 1, out dev) != 0 || dev == null) return list;
      Guid iid = typeof(IAudioSessionManager2).GUID;
      object o;
      if (dev.Activate(ref iid, 23, IntPtr.Zero, out o) != 0) return list;
      IAudioSessionEnumerator se;
      if (((IAudioSessionManager2)o).GetSessionEnumerator(out se) != 0) return list;
      int n; se.GetCount(out n);
      for (int i = 0; i < n; i++) {
        IAudioSessionControl2 c;
        if (se.GetSession(i, out c) != 0 || c == null) continue;
        uint pid; c.GetProcessId(out pid);
        if (pids.Contains(pid)) list.Add((ISimpleAudioVolume)c);
      }
      return list;
    }
    public static float Get() {
      foreach (var v in Find()) { float f; if (v.GetMasterVolume(out f) == 0) return f; }
      return -1f;
    }
    public static bool Set(float level) {
      bool any = false; Guid g = Guid.Empty;
      foreach (var v in Find()) if (v.SetMasterVolume(Math.Max(0f, Math.Min(1f, level)), ref g) == 0) any = true;
      return any;
    }
  }
}
'@
} catch { $audio = $false }

$managerType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]
$propsType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties]
$streamType = [Windows.Storage.Streams.IRandomAccessStreamWithContentType]
$manager = Await ($managerType::RequestAsync()) $managerType
$culture = [Globalization.CultureInfo]::InvariantCulture

function Find-Spotify { $manager.GetSessions() | Where-Object { $_.SourceAppUserModelId -match 'Spotify' } | Select-Object -First 1 }

# a real stream reader, so waiting for commands never blocks the status updates
$stdin = New-Object System.IO.StreamReader([Console]::OpenStandardInput(), [Text.UTF8Encoding]::new($false))
$pending = $stdin.ReadLineAsync()
$lastKey = ''
$coverTries = 0
$volume = -1
$volumeAt = [DateTime]::MinValue

while ($true) {
    if (-not (Get-Process -Id PARENTID -ErrorAction SilentlyContinue)) { break }
    try {
        while ($pending.IsCompleted) {
            $cmd = $pending.Result
            if ($null -eq $cmd) { exit }
            $parts = $cmd.Trim().Split(' ')
            $s = Find-Spotify
            switch ($parts[0]) {
                'toggle'  { if ($s) { $null = Await ($s.TryTogglePlayPauseAsync()) ([bool]) } }
                'next'    { if ($s) { $null = Await ($s.TrySkipNextAsync()) ([bool]) } }
                'prev'    { if ($s) { $null = Await ($s.TrySkipPreviousAsync()) ([bool]) } }
                'shuffle' { if ($s) { $null = Await ($s.TryChangeShuffleActiveAsync([bool]::Parse($parts[1]))) ([bool]) } }
                'repeat'  { if ($s) { $null = Await ($s.TryChangeAutoRepeatModeAsync([Windows.Media.MediaPlaybackAutoRepeatMode][int]$parts[1])) ([bool]) } }
                'seek'    { if ($s) { $null = Await ($s.TryChangePlaybackPositionAsync([long]$parts[1] * 10000)) ([bool]) } }
                'volume'  { if ($audio) { $null = [SoberAudio.Spotify]::Set([float]::Parse($parts[1], $culture)); $volume = [SoberAudio.Spotify]::Get(); $volumeAt = [DateTime]::Now } }
            }
            $pending = $stdin.ReadLineAsync()
        }

        $s = Find-Spotify
        if ($s) {
            $d = Await ($s.TryGetMediaPropertiesAsync()) $propsType
            $time = $s.GetTimelineProperties()
            $info = $s.GetPlaybackInfo()
            $playing = $info.PlaybackStatus.ToString() -eq 'Playing'
            $pos = $time.Position.TotalMilliseconds
            if ($playing) { $pos += [math]::Max(0, ([DateTimeOffset]::Now - $time.LastUpdatedTime).TotalMilliseconds) }
            if ($audio -and ([DateTime]::Now - $volumeAt).TotalSeconds -gt 2) { $volume = [SoberAudio.Spotify]::Get(); $volumeAt = [DateTime]::Now }
            $o = [ordered]@{
                title = $d.Title; artist = $d.Artist; album = $d.AlbumTitle
                pos = [long]$pos; duration = [long]$time.EndTime.TotalMilliseconds; playing = $playing
                volume = [double]$volume; canShuffle = [bool]$info.Controls.IsShuffleEnabled; canRepeat = [bool]$info.Controls.IsRepeatEnabled
            }
            if ($null -ne $info.IsShuffleActive) { $o.shuffle = [bool]$info.IsShuffleActive }
            if ($null -ne $info.AutoRepeatMode) { $o.repeat = [int]$info.AutoRepeatMode }
            $key = "$($d.Title)|$($d.Artist)"
            if ($key -ne $lastKey) { $lastKey = $key; $coverTries = 4 }
            if ($coverTries -gt 0) {
                $coverTries--
                try {
                    if ($d.Thumbnail) {
                        $ras = Await ($d.Thumbnail.OpenReadAsync()) $streamType
                        $st = [System.IO.WindowsRuntimeStreamExtensions]::AsStreamForRead($ras)
                        $ms = New-Object System.IO.MemoryStream
                        $st.CopyTo($ms); $st.Dispose()
                        $o.cover = [Convert]::ToBase64String($ms.ToArray())
                    }
                } catch {}
            }
            [Console]::WriteLine(($o | ConvertTo-Json -Compress))
        } else {
            $lastKey = ''
            [Console]::WriteLine('{"none":true}')
        }
    } catch {
        $msg = $_.Exception.Message -replace '[\r\n"\\]', ' '
        [Console]::WriteLine('{"error":"' + $msg + '"}')
    }
    Start-Sleep -Milliseconds 300
}
