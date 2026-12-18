package com.example.pertemuan14.viewmodel

import com.example.pertemuan14.modeldata.Siswa

sealed interface StatusUiSiswa {
    data class Success(val siswa: List<Siswa>) : StatusUiSiswa
    object Error : StatusUiSiswa
    object Loading : StatusUiSiswa
}