$ErrorActionPreference='Stop'
[Console]::OutputEncoding=[Text.UTF8Encoding]::new($false)
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$mgr=[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime]
$props=[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties,Windows.Media.Control,ContentType=WindowsRuntime]
$streamType=[Windows.Storage.Streams.IRandomAccessStreamWithContentType,Windows.Storage.Streams,ContentType=WindowsRuntime]
$inType=[Windows.Storage.Streams.IInputStream,Windows.Storage.Streams,ContentType=WindowsRuntime]
$toStream=[System.IO.WindowsRuntimeStreamExtensions].GetMethod('AsStreamForRead',[type[]]@($inType))
$async=[System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.IsGenericMethod -and $_.GetParameters().Length -eq 1 -and $_.GetGenericArguments().Length -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' } | Select-Object -First 1
function Read-Result($op,$type){
 $task=$async.MakeGenericMethod($type).Invoke($null,@($op))
 if(!$task.Wait(4000)){throw 'Media timeout'}
 $task.Result
}
$manager=Read-Result ($mgr::RequestAsync()) $mgr
$lastKey=''
$coverTries=0
$lastCover=''
while(Get-Process -Id PARENTID -ErrorAction SilentlyContinue){
 try{
 $session=$manager.GetSessions() | Where-Object { $_.SourceAppUserModelId -match 'Spotify' } | Select-Object -First 1
 if($session){
  $data=Read-Result ($session.TryGetMediaPropertiesAsync()) $props
  $time=$session.GetTimelineProperties()
  $playing=$session.GetPlaybackInfo().PlaybackStatus.ToString() -eq 'Playing'
  $pos=$time.Position.TotalMilliseconds
  if($playing){$pos+=[math]::Max(0,([DateTimeOffset]::Now-$time.LastUpdatedTime).TotalMilliseconds)}
  $out=@{title=$data.Title;artist=$data.Artist;pos=[long]$pos;duration=[long]$time.EndTime.TotalMilliseconds;playing=$playing}
  $key=[string]$data.Artist+'|'+[string]$data.Title
  if($key -ne $lastKey){$lastKey=$key;$coverTries=4;$lastCover=''}
  if($coverTries -gt 0){
   $coverTries--
   try{
    if($data.Thumbnail){
     $ras=Read-Result ($data.Thumbnail.OpenReadAsync()) $streamType
     $st=$toStream.Invoke($null,@($ras))
     $ms=New-Object System.IO.MemoryStream
     $st.CopyTo($ms);$st.Dispose()
     if($ms.Length -gt 0){
      $cover=[Convert]::ToBase64String($ms.ToArray())
      if($cover -ne $lastCover){$lastCover=$cover;$out.cover=$cover}
     }
    }
   }catch{}
  }
  $line=$out|ConvertTo-Json -Compress
  [Console]::WriteLine($line)
 }else{[Console]::WriteLine('{}')}
 }catch{[Console]::WriteLine('null')}
 Start-Sleep -Milliseconds 850
}
