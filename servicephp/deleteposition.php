<?php
require_once 'config.php';
header('Content-Type: application/json; charset=utf-8');

// array for JSON response
$response = array();

// The Android app sends this parameter with POST (form-encoded).
// GET is also accepted for compatibility with the existing scripts' convention.
$idposition = isset($_REQUEST['idposition']) ? trim($_REQUEST['idposition']) : '';

if ($idposition === '') {
    $response["success"] = 0;
    $response["message"] = "Missing required fields";
    echo json_encode($response);
    exit;
}

$idValid = filter_var($idposition, FILTER_VALIDATE_INT);
if ($idValid === false || $idValid <= 0) {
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

// verify that the position exists before deleting it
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

// delete only the matching record
$stmt = mysqli_prepare($con, "DELETE FROM position WHERE idposition = ?");
mysqli_stmt_bind_param($stmt, "i", $idValid);
$result = mysqli_stmt_execute($stmt);
mysqli_stmt_close($stmt);
mysqli_close($con);

if ($result) {
    $response["success"] = 1;
    $response["message"] = "Position deleted successfully";
} else {
    $response["success"] = 0;
    $response["message"] = "Failed to delete position";
}

echo json_encode($response);
?>
