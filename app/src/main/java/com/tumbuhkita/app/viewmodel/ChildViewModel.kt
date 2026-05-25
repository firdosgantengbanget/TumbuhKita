package com.tumbuhkita.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tumbuhkita.app.data.model.Child
import com.tumbuhkita.app.data.model.GrowthRecord
import com.tumbuhkita.app.data.repository.ChildRepository
import kotlinx.coroutines.launch

class ChildViewModel : ViewModel() {

    private val repository = ChildRepository()

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _children = MutableLiveData<List<Child>>()
    val children: LiveData<List<Child>> = _children

    private val _growthRecords = MutableLiveData<List<GrowthRecord>>()
    val growthRecords: LiveData<List<GrowthRecord>> = _growthRecords

    private val _operationResult = MutableLiveData<Result<String>>()
    val operationResult: LiveData<Result<String>> = _operationResult

    // ===================== CHILD =====================

    fun loadChildren() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                _children.value = repository.getChildren()
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ✅ FIX: pakai gender
    fun addChild(name: String, ageMonths: Int, gender: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val id = repository.addChild(name, ageMonths, gender)

                if (id != null) {
                    _operationResult.value =
                        Result.success("Data anak berhasil ditambahkan")
                    loadChildren()
                } else {
                    throw Exception("Gagal menambah data anak")
                }

            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ✅ FIX: pakai gender
    fun updateChild(
        childId: String,
        name: String,
        ageMonths: Int,
        gender: String
    ) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val ok = repository.updateChild(childId, name, ageMonths, gender)

                if (ok) {
                    _operationResult.value =
                        Result.success("Data anak berhasil diperbarui")
                    loadChildren()
                } else {
                    throw Exception("Gagal memperbarui data anak")
                }

            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ===================== FOTO ANAK =====================
    fun updateChildPhoto(childId: String, photoUrl: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                repository.updateChildPhoto(childId, photoUrl)

                _operationResult.value =
                    Result.success("Foto anak berhasil diperbarui!")

                loadChildren()

            } catch (e: Exception) {
                _operationResult.value =
                    Result.failure(Exception("Gagal memperbarui foto anak"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteChild(childId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val ok = repository.deleteChild(childId)

                if (ok) {
                    _operationResult.value =
                        Result.success("Data anak berhasil dihapus")
                    loadChildren()
                } else {
                    throw Exception("Gagal menghapus data anak")
                }

            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ===================== GROWTH RECORD =====================

    fun loadGrowthRecords(childId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                _growthRecords.value = repository.getGrowthRecords(childId)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addGrowthRecord(
        childId: String,
        ageMonths: Int,
        weight: Double,
        height: Double
    ) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val ok = repository.addGrowthRecord(childId, ageMonths, weight, height)

                if (ok) {
                    _operationResult.value =
                        Result.success("Catatan pertumbuhan disimpan")
                    loadGrowthRecords(childId)
                } else {
                    throw Exception("Gagal menyimpan catatan")
                }

            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateGrowthRecord(
        recordId: String,
        childId: String,
        ageMonths: Int,
        weight: Double,
        height: Double
    ) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val ok = repository.updateGrowthRecord(recordId, ageMonths, weight, height)

                if (ok) {
                    _operationResult.value =
                        Result.success("Catatan berhasil diperbarui")
                    loadGrowthRecords(childId)
                } else {
                    throw Exception("Gagal memperbarui catatan")
                }

            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteGrowthRecord(recordId: String, childId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val ok = repository.deleteGrowthRecord(recordId)

                if (ok) {
                    _operationResult.value =
                        Result.success("Catatan berhasil dihapus")
                    loadGrowthRecords(childId)
                } else {
                    throw Exception("Gagal menghapus catatan")
                }

            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}