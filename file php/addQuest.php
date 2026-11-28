<?php
require_once("db.php");

if (isset($_POST['iduser'], $_POST['name'], $_POST['difficulty'], $_POST['deadline'], $_POST['recurring'])) {
    $iduser      = (int) $_POST['iduser'];
    $name         = $_POST['name'];
    $difficulty   = $_POST['difficulty'];
    $deadline     = $_POST['deadline'];
    $recurring = (int) $_POST['recurring'];

    $detail = (isset($_POST['detail']) && $_POST['detail'] !== "") ? $_POST['detail'] : null;

    $repeater = null;
    if ($recurring == 1) {
        $repeater = isset($_POST['repeater']) ? (int) $_POST['repeater'] : 0;
        if ($repeater<1 || $repeater>7) {   // cek: kurang dari 1 ATAU lebih dari 7
            echo json_encode(array("result" => "ERROR", "message" => "Interval must be 1-7 days"));
            die();
        }
    }

    $stmt = $c->prepare("INSERT INTO quests (iduser, name, difficulty, detail, deadline, recurring, repeater)
                     VALUES (?, ?, ?, ?, ?, ?, ?)");
    $stmt->bind_param("issssii", $iduser, $name, $difficulty, $detail, $deadline, $recurring, $repeater);

    try {
        $stmt->execute();
        echo json_encode(array("result" => "SUCCESS", "message" => "Quest accepted"));
    } catch (mysqli_sql_exception $e) {
        echo json_encode(array("result" => "ERROR", "message" => $e->getMessage()));
    }
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Missing data"));
}