<?php
require_once("db.php");

if (isset($_POST['username']) && isset($_POST['password'])) {
    $username = $_POST['username'];
    $password = $_POST['password'];                      

    $hash = password_hash($password, PASSWORD_DEFAULT);

    $stmt = $c->prepare("INSERT INTO users (username, password_hash, last_active, last_penalty)
                         VALUES (?, ?, CURDATE(), CURDATE())");
        $stmt->bind_param("ss", $username, $hash);
    try {
        $stmt->execute();
        echo json_encode(array("result" => "SUCCESS", "message" => "Success to register"));
    } catch (mysqli_sql_exception $e) {
        echo json_encode(array("result" => "ERROR", "message" => "Username already taken, please try another username"));
    }
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Username and password are required"));
}
?>