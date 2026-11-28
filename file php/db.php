<?php
header("Access-Control-Allow-Origin: *");
try {
    $c = new mysqli("localhost", "root", "", "guild");
} catch (Exception $e) {
    echo json_encode(array("result" => "ERROR", "message" => $e->getMessage()));
    die();
}