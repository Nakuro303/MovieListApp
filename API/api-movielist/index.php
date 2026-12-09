<?php
    $servername = "127.0.0.1";
    $database = "movielistapp";
    $username = "root";
    $password = "";

    $conn = mysqli_connect($servername, $username, $password, $database);

    $table = $_GET['table'] ?? '';
    if ($table == "user") {
        $result = mysqli_query($conn, "SELECT id, full_name, username FROM user ORDER BY full_name ASC");
    } else {
        $result = mysqli_query($conn, "SELECT * FROM announcement ORDER BY created_at DESC, id DESC");
    }

    $data = [];
    while ($row = mysqli_fetch_assoc($result)) {
        $data[] = $row;
    }

    echo json_encode($data);