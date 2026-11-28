<?php
require_once("db.php");

if (isset($_POST['iduser'])) {
    $iduser = (int) $_POST['iduser'];

    $stmt = $c->prepare("SELECT *, DATEDIFF(deadline, CURDATE()) AS remaining
                         FROM quests
                         WHERE iduser = ? AND status = 'active'
                         ORDER BY deadline ASC");
    $stmt->bind_param("i", $iduser);
    $stmt->execute();
    $result = $stmt->get_result();

    $array = array();
    while ($row = $result->fetch_assoc()) {
        $array[] = $row;
    }
    echo json_encode(array("result" => "SUCCESS", "data" => $array));
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Missing data."));
}