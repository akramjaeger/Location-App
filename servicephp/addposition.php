<?php
require_once 'config.php';
$numero=$_GET['numero'];
$pseudo=$_GET['pseudo'];
$longitude=$_GET['longitude'];
$latitude=$_GET['latitude'];

// array for JSON response
$response = array();

$con= mysqli_connect($server,$user,$mp,$database,$port);
// insert into friend
$result = mysqli_query($con,"insert into position (longitude,latitude,pseudo,numero) 
                            values('$longitude','$latitude','$pseudo','$numero')") or die(mysqli_error());
if($result)
    $response["success"]=1;
    else
    $response["success"]=0;

    echo json_encode ($response);
?>