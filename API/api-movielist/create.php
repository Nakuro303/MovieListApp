<?php
    $servername = "127.0.0.1";
    $database = "movielistapp";
    $username = "root";
    $password = "";

    $conn = mysqli_connect($servername, $username, $password, $database);

    $table = $_POST['table'] ?? '';
    $saved = false;

    if ($table == "user") {
        $fullName = mysqli_real_escape_string($conn, trim($_POST['full_name'] ?? ''));
        $user = mysqli_real_escape_string($conn, trim($_POST['username'] ?? ''));
        $pass = $_POST['password'] ?? '';
        if ($fullName == "" || $user == "" || $pass == "") {
            echo json_encode(["status" => "empty_data"]);
            exit;
        }
        if (strlen($pass) < 6) {
            echo json_encode(["status" => "password_too_short"]);
            exit;
        }
        $check = mysqli_query($conn, "SELECT id FROM user WHERE username = '$user'");
        if (mysqli_num_rows($check) > 0) {
            echo json_encode(["status" => "username_taken"]);
            exit;
        }
        $hash = password_hash($pass, PASSWORD_DEFAULT);
        $saved = mysqli_query($conn, "INSERT INTO user (full_name, username, password) VALUES ('$fullName', '$user', '$hash')");
    } else if ($table == "announcement") {
        $title = mysqli_real_escape_string($conn, trim($_POST['title'] ?? ''));
        $content = mysqli_real_escape_string($conn, trim($_POST['content'] ?? ''));
        if ($title == "" || $content == "") {
            echo json_encode(["status" => "empty_data"]);
            exit;
        }
        $saved = mysqli_query($conn, "INSERT INTO announcement (title, content) VALUES ('$title', '$content')");
    }

    if ($saved) {
        echo json_encode(["status" => "success"]);
    } else {
        echo json_encode(["status" => "failed"]);
    }