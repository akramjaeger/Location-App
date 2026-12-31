<?php
require_once 'config.php';
header('Content-Type: application/json; charset=utf-8');

// array for JSON response
$response = array();

// The Android app sends these parameters with POST (form-encoded).
// GET is also accepted for compatibility with the existing scripts' convention.
$idposition = isset($_REQUEST['idposition']) ? trim($_REQUEST['idposition']) : '';
$pseudo = isset($_REQUEST['pseudo']) ? trim($_REQUEST['pseudo']) : '';
$numero = isset($_REQUEST['numero']) ? trim($_REQUEST['numero']) : '';
$longitude = isset($_REQUEST['longitude']) ? trim($_REQUEST['longitude']) : '';
$latitude = isset($_REQUEST['latitude']) ? trim($_REQUEST['latitude']) : '';

if ($idposition === '' || $pseudo === '' || $numero === '' || $longitude === '' || $latitude === '') {
    $response["success"] = 0;
    $response["message"] = "Missing required fields";
    echo json_encode($response);
    exit;
}

$idValid = filter_var($idposition, FILTER_VALIDATE_INT);
if ($idValid === false || $idValid <= 0
        || !is_numeric($longitude) || !is_numeric($latitude)
        || (float)$latitude < -90 || (float)$latitude > 90
        || (float)$longitude < -180 || (float)$longitude > 180) {
    $response["success"] = 0;
    $response["message"] = "Invalid parameters";
    echo json_encode($response);
    exit;
}

$con = mysqli_connect($server, $user, $mp, $database, $port);
if (!$con) {
    $response["success"] = 0;
    $response["message"] = "Database connection failed";
    echo json_encode($response);
    exit;
}

// verify that the position exists (an update must never insert a new record)
$stmt = mysqli_prepare($con, "SELECT idposition FROM position WHERE idposition = ?");
mysqli_stmt_bind_param($stmt, "i", $idValid);
mysqli_stmt_execute($stmt);
mysqli_stmt_store_result($stmt);
if (mysqli_stmt_num_rows($stmt) == 0) {
    mysqli_stmt_close($stmt);
    mysqli_close($con);
    $response["success"] = 0;
    $response["message"] = "Position not found";
    echo json_encode($response);
    exit;
}
mysqli_stmt_close($stmt);

// update only the matching record
$stmt = mysqli_prepare($con, "UPDATE position SET pseudo = ?, numero = ?, longitude = ?, latitude = ? WHERE idposition = ?");
mysqli_stmt_bind_param($stmt, "ssssi", $pseudo, $numero, $longitude, $latitude, $idValid);
$result = mysqli_stmt_execute($stmt);
mysqli_stmt_close($stmt);
mysqli_close($con);

if ($result) {
    $response["success"] = 1;
    $response["message"] = "Position updated successfully";
} else {
    $response["success"] = 0;
    $response["message"] = "Failed to update position";
}

echo json_encode($response);
?>
