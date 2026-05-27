package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FileBoardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FileBoardDatabase.getDatabase(application)
    private val repository = FileBoardRepository(db.dao())
    private val geminiService = GeminiService()

    // Database Streams
    val projects: StateFlow<List<BoardProject>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Project ID
    private val _selectedProjectId = MutableStateFlow<Int?>(null)
    val selectedProjectId: StateFlow<Int?> = _selectedProjectId.asStateFlow()

    // Load active cards based on chosen project ID
    val allCards: StateFlow<List<FileBoardCard>> = _selectedProjectId
        .flatMapLatest { id ->
            if (id != null) repository.getCardsForBoard(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _viewMode = MutableStateFlow("Kanban") // "Kanban", "Folder Explorer", "Analytics"
    val viewMode = _viewMode.asStateFlow()

    private val _selectedCard = MutableStateFlow<FileBoardCard?>(null)
    val selectedCard = _selectedCard.asStateFlow()

    private val _isAddingCard = MutableStateFlow(false)
    val isAddingCard = _isAddingCard.asStateFlow()

    private val _isAddingProject = MutableStateFlow(false)
    val isAddingProject = _isAddingProject.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing = _isAnalyzing.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed the database if it is currently empty
            repository.seedDatabaseIfEmpty()
            
            // Default select the first project
            projects.first { it.isNotEmpty() }.let { list ->
                if (_selectedProjectId.value == null && list.isNotEmpty()) {
                    _selectedProjectId.value = list.first().id
                }
            }
        }
    }

    // Column definitions
    val columns = listOf("Incoming", "Reviewing", "Approved", "Published", "Archived")

    fun selectProject(project: BoardProject) {
        _selectedProjectId.value = project.id
        // Reset secondary panels
        _selectedCard.value = null
        _isAddingCard.value = false
    }

    fun setViewMode(mode: String) {
        _viewMode.value = mode
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCard(card: FileBoardCard?) {
        _selectedCard.value = card
    }

    fun setAddingCard(show: Boolean) {
        _isAddingCard.value = show
    }

    fun setAddingProject(show: Boolean) {
        _isAddingProject.value = show
    }

    // Interactive file movement right or left
    fun shiftCardColumn(card: FileBoardCard, moveRight: Boolean) {
        val currentIndex = columns.indexOf(card.columnName)
        if (currentIndex < 0) return
        
        val targetIndex = if (moveRight) currentIndex + 1 else currentIndex - 1
        if (targetIndex in columns.indices) {
            val updatedCard = card.copy(columnName = columns[targetIndex])
            viewModelScope.launch {
                repository.updateCard(updatedCard)
                // If the modified card is open in details, update selection
                if (_selectedCard.value?.id == card.id) {
                    _selectedCard.value = updatedCard
                }
            }
        }
    }

    fun deleteCard(card: FileBoardCard) {
        viewModelScope.launch {
            repository.deleteCard(card)
            if (_selectedCard.value?.id == card.id) {
                _selectedCard.value = null
            }
        }
    }

    fun toggleFavorite(card: FileBoardCard) {
        viewModelScope.launch {
            val updated = card.copy(isFavorite = !card.isFavorite)
            repository.updateCard(updated)
            if (_selectedCard.value?.id == card.id) {
                _selectedCard.value = updated
            }
        }
    }

    fun addProject(name: String, vertical: String, description: String) {
        viewModelScope.launch {
            val newId = repository.insertProject(
                BoardProject(
                    name = name,
                    vertical = vertical,
                    description = description,
                    storageUsed = "0 KB"
                )
            ).toInt()
            _selectedProjectId.value = newId
            _isAddingProject.value = false
        }
    }

    fun createAndAnalyzeFileCard(
        fileName: String,
        fileType: String,
        description: String,
        folder: String,
        size: String = "4.2 MB"
    ) {
        val currentBoardId = _selectedProjectId.value ?: return
        
        viewModelScope.launch {
            _isAddingCard.value = false
            _isAnalyzing.value = true

            // Trigger AI processing in the background asynchronously
            val aiResult = geminiService.analyzeFile(fileName, fileType, description)

            // Compile card data
            val newCard = FileBoardCard(
                boardId = currentBoardId,
                fileName = fileName,
                fileSize = size,
                fileType = fileType,
                columnName = "Incoming",
                description = description,
                tags = "AI-Analyzed|${fileType}",
                aiSummary = aiResult.summary,
                aiClass = aiResult.classifiedType,
                aiEntities = aiResult.extractedEntities,
                version = 1,
                originalFolder = if (folder.isBlank()) "SharedDrive/Uploads" else folder,
                duplicateWarning = aiResult.duplicateWarning
            )

            repository.insertCard(newCard)
            _isAnalyzing.value = false
        }
    }

    fun resetAndPreseed() {
        viewModelScope.launch {
            // Delete all projects and cards by destroying database records
            // For a prototype, simply clearing and seeding is ultra clean
            viewModelScope.launch {
                val list = projects.value
                list.forEach { repository.deleteProject(it) }
                repository.seedDatabaseIfEmpty()
                projects.first { it.isNotEmpty() }.let {
                    _selectedProjectId.value = it.first().id
                }
            }
        }
    }
}

class FileBoardViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FileBoardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FileBoardViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
