<?php
require_once("db.php");

if (isset($_POST['username']) && isset($_POST['password'])) {
    $username = $_POST['username'];
    $password = $_POST['password'];

    $stmt = $c->prepare("SELECT * FROM users WHERE username = ?");
    $stmt->bind_param("s", $username);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($row = $result->fetch_assoc()) {
        if (password_verify($password, $row['password_hash'])) {
            unset($row['password_hash']);
            echo json_encode(array("result" => "SUCCESS", "data" => $row));
        } else {
            echo json_encode(array("result" => "ERROR", "message" => "Invalid username or password"));
        }
    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Invalid username or password"));
    }
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Username and password are required"));
}