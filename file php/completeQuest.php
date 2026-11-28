<?php
require_once("db.php");

if (isset($_POST['idquest'], $_POST['iduser'])) {
    $idquest = (int) $_POST['idquest'];
    $iduser  = (int) $_POST['iduser'];

    
    $stmt = $c->prepare("SELECT *, DATEDIFF(deadline, CURDATE()) AS remaining
                     FROM quests WHERE id = ? AND iduser = ? AND status = 'active'");
    $stmt->bind_param("ii", $idquest, $iduser);
    $stmt->execute();
    $quest = $stmt->get_result()->fetch_assoc();

    if (!$quest) {
        echo json_encode(array("result" => "ERROR", "message" => "Quest not found"));
        die();
    }

    $rewards = array("easy" => 20, "normal" => 50, "hard" => 100);
    $xp   = $rewards[$quest['difficulty']];
    $gold = intdiv($xp, 2);

    if ($quest['recurring'] == 1) {
        if ($quest['remaining'] >= $quest['repeater']) {
            echo json_encode(array("result" => "ERROR", "message" => "Quest ini sudah diselesaikan hari ini"));
            die();
        }
        $stmt = $c->prepare("UPDATE quests SET deadline = DATE_ADD(CURDATE(), INTERVAL ? DAY) WHERE id = ?");
        $stmt->bind_param("ii", $quest['repeater'], $idquest);
    } else {
        $stmt = $c->prepare("UPDATE quests SET status ='done' WHERE id = ?");
        $stmt->bind_param("i", $idquest);
    }
    $stmt->execute();

    // 4. Update user: tambah xp dan gold, catat last_active
    $stmt = $c->prepare("UPDATE users SET xp = xp + ?, gold = gold+?, last_active = CURDATE() WHERE id = ?");
    $stmt->bind_param("iii", $xp, $gold, $iduser);
    $stmt->execute();

    echo json_encode(array("result" => "SUCCESS", "xp_gained" => $xp, "gold_gained" => $gold));
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Missing data."));
}