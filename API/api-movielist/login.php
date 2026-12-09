<?php
    $servername = "127.0.0.1";
    $database = "movielistapp";
    $username = "root";
    $password = "";

    $conn = mysqli_connect($servername, $username, $password, $database);

    $role = $_POST['role'] ?? 'user';
    $user = mysqli_real_escape_string($conn, trim($_POST['username'] ?? ''));
    $pass = $_POST['password'] ?? '';
    if ($role == "admin") {
        $result = mysqli_query($conn, "SELECT * FROM admin WHERE username = '$user'");
    } else {
        $result = mysqli_query($conn, "SELECT * FROM user WHERE username = '$user'");
    }
    $row = mysqli_fetch_assoc($result);
    if (!$row) {
        echo json_encode(["status" => "username_not_found"]);
    } else if (!password_verify($pass, $row['password'])) {
        echo json_encode(["status" => "wrong_password"]);
    } else {
        echo json_encode([
            "status" => "success",
            "id" => $row['id'],
            "full_name" => $row['full_name'] ?? "Admin",
            "username" => $row['username']
        ]);
    }