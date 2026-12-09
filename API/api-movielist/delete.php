<?php
    $servername = "127.0.0.1";
    $database = "movielistapp";
    $username = "root";
    $password = "";

    $conn = mysqli_connect($servername, $username, $password, $database);

    $table = $_POST['table'] ?? '';
    $id = (int) ($_POST['id'] ?? 0);
    $deleted = false;
    if ($table == "user") {
        $deleted = mysqli_query($conn, "DELETE FROM user WHERE id = $id");
    } else if ($table == "announcement") {
        $deleted = mysqli_query($conn, "DELETE FROM announcement WHERE id = $id");
    }
    if ($deleted && mysqli_affected_rows($conn) > 0) {
        echo json_encode(["status" => "success"]);
    } else {
        echo json_encode(["status" => "failed"]);
    }