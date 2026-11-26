package com.maxrave.tunova.expect

actual fun getDownloadFolderPath(): String = System.getProperty("user.home") + "/Downloads"