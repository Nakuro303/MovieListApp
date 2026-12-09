package com.nim31230013nim31230024.movielistapp

object AppConfig {
    const val IP_SERVER = "http://10.0.2.2"
    const val URL_API = "$IP_SERVER/api-movielist"
    const val URL_INDEX = "$URL_API/index.php"
    const val URL_CREATE = "$URL_API/create.php"
    const val URL_DELETE = "$URL_API/delete.php"
    const val URL_LOGIN = "$URL_API/login.php"
    const val URL_USERS = "$URL_INDEX?table=user"
    const val URL_ANNOUNCEMENT = "$URL_INDEX?table=announcement"
    const val URL_TVMAZE = "https://api.tvmaze.com/shows?page=0"
    const val MOVIE_COUNT = 100
}