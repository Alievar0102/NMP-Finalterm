<?php
require_once("db.php");

if (!isset($_POST['iduser']) || (!isset($_POST['skin']) && !isset($_POST['job']))) {
    echo json_encode(array("result" => "ERROR", "message" => "Missing data."));
    die();
}

$iduser = (int) $_POST['iduser'];

// 1. Ganti skin (hanya 1 atau 2)
if (isset($_POST['skin'])) {
    $skin = (int) $_POST['skin'];
    if ($skin < 1 || $skin > 2) {
        echo json_encode(array("result" => "ERROR", "message" => "Skin tidak tersedia"));
        die();
    }
    $stmt = $c->prepare("UPDATE users SET skin = ? WHERE id = ?");
    $stmt->bind_param("ii", $skin, $iduser);
    $stmt->execute();
}

// 2. Ganti job (hanya dari daftar yang diizinkan)
if (isset($_POST['job'])) {
    $job  = $_POST['job'];
    $jobs = array("Novice", "Warrior", "Mage", "Archer", "Rogue");
    if (!in_array($job, $jobs)) {
        echo json_encode(array("result" => "ERROR", "message" => "Job tidak tersedia"));
        die();
    }
    $stmt = $c->prepare("UPDATE users SET job = ? WHERE id = ?");
    $stmt->bind_param("si", $job, $iduser);
    $stmt->execute();
}

echo json_encode(array("result" => "SUCCESS", "message" => "Profile updated"));