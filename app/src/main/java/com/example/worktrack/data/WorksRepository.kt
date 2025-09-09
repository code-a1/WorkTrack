package com.example.worktrack.data

class WorksRepository(private val workDao: WorkDao) {
    suspend fun insertWork(work: Work) = workDao.insertWork(work)

    fun getAllWorks() = workDao.getAllWorks()

    suspend fun getWorkByName(name: String) = workDao.getWorkByName(name)

    suspend fun updateWork(work: Work) = workDao.updateWork(work)

    suspend fun getWorkByID(id: Int) = workDao.getWorkByID(id)

    suspend fun deleteWorkByID(id: Int) = workDao.deleteWorkByID(id)

    suspend fun getAllWorksSync() = workDao.getAllWorksSync()
}