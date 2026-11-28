<?php
require_once("db.php");


function getRank($xp) {
    $ranks = array("S" => 2100, "A" => 1500, "B" => 1000, "C" => 600, "D" => 300, "E" => 100, "F" => 0);
    foreach ($ranks as $rank => $minXp) {
        if ($xp>=$minXp) {
            return $rank;
        }
    }
}

if (isset($_POST['iduser'])) {
    $iduser = (int) $_POST['iduser'];

    
    $stmt = $c->prepare("SELECT *, DATEDIFF(CURDATE(), GREATEST(last_penalty, DATE_ADD(last_active, INTERVAL 2 DAY))) AS penalty_days
                         FROM users WHERE id = ?");
    $stmt->bind_param("i", $iduser);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();

    if (!$user) {
        echo json_encode(array("result" => "ERROR", "message" => "User not found"));
        die();
    }

    
    $penalty = 0;
    if ($user['penalty_days'] > 0) {
        $penalty = $user['penalty_days'] * 20;
    }
    $newXp = max($user['xp'] - $penalty, 0);

    
    $stmt = $c->prepare("UPDATE users SET xp = ?, last_penalty = CURDATE() WHERE id = ?");
    $stmt->bind_param("ii", $newXp, $iduser);
    $stmt->execute();

    
    unset($user['password_hash'], $user['penalty_days']);
    $user['xp']= $newXp;
    $user['rank']= getRank($newXp);
    $user['penalty']= $penalty;          

    echo json_encode(array("result" => "SUCCESS", "data" => $user));
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Missing data."));
}