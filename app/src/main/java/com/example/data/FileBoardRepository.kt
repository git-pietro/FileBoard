package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FileBoardRepository(private val dao: FileBoardDao) {

    val allProjects: Flow<List<BoardProject>> = dao.getAllProjects()

    fun getCardsForBoard(boardId: Int): Flow<List<FileBoardCard>> = dao.getCardsForBoard(boardId)

    suspend fun insertProject(project: BoardProject): Long = withContext(Dispatchers.IO) {
        dao.insertProject(project)
    }

    suspend fun deleteProject(project: BoardProject) = withContext(Dispatchers.IO) {
        dao.deleteProject(project)
    }

    suspend fun insertCard(card: FileBoardCard): Long = withContext(Dispatchers.IO) {
        dao.insertCard(card)
    }

    suspend fun updateCard(card: FileBoardCard) = withContext(Dispatchers.IO) {
        dao.updateCard(card)
    }

    suspend fun deleteCard(card: FileBoardCard) = withContext(Dispatchers.IO) {
        dao.deleteCard(card)
    }

    suspend fun deleteCardById(cardId: Int) = withContext(Dispatchers.IO) {
        dao.deleteCardById(cardId)
    }

    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        // We read projects list from FLOW safely to confirm if database is empty
        val currentProjects = dao.getAllProjects().firstOrNull() ?: emptyList()
        if (currentProjects.isEmpty()) {
            // Seed Project 1: Architecture & Engineering B2B Segment
            val proj1Id = dao.insertProject(
                BoardProject(
                    name = "Residential Loft (Uptown)",
                    vertical = "Architecture & Engineering",
                    description = "Comprehensive reconstruction mapping & material approvals for the Loft 4B renovation.",
                    storageUsed = "234.3 MB"
                )
            ).toInt()

            // Seed Cards for Project 1
            dao.insertCard(
                FileBoardCard(
                    boardId = proj1Id,
                    fileName = "loft_schematic_3D_v2.dwg",
                    fileSize = "45.2 MB",
                    fileType = "CAD",
                    columnName = "Reviewing",
                    description = "Three-dimensional mesh file representing main steel-beams and brick masonry load bearings.",
                    tags = "3D-CAD|Structural|v2",
                    aiSummary = "Structural drawing showing a 3D structural outline. Verified compliance with Load Limit DIN-1055.",
                    aiClass = "3D CAD Model",
                    aiEntities = "Structure: Structural steel frame, Focus: Load-bearing pillars, Software: AutoCAD v2026",
                    version = 2,
                    originalFolder = "SharedDrive/Projects/Loft4B/CAD",
                    isFavorite = true
                )
            )

            dao.insertCard(
                FileBoardCard(
                    boardId = proj1Id,
                    fileName = "fire_safety_cert.pdf",
                    fileSize = "3.8 MB",
                    fileType = "PDF",
                    columnName = "Approved",
                    description = "Local fire department compliance and evacuation validation guidelines.",
                    tags = "Legal|Permit|FireSafety",
                    aiSummary = "Official document certifying flame-retardant compliance of the floor materials. Entity extracted: Approved for up to 150 occupancies.",
                    aiClass = "Regulatory Compliance Certificate",
                    aiEntities = "Approver: Munich Inspectorate, Safety Level: F-90 Standard, Approved Date: May 2026",
                    version = 1,
                    originalFolder = "SharedDrive/Projects/Loft4B/Regulatory",
                    isFavorite = false
                )
            )

            dao.insertCard(
                FileBoardCard(
                    boardId = proj1Id,
                    fileName = "hardwood_sourcing_costs.xlsx",
                    fileSize = "1.1 MB",
                    fileType = "RESEARCH",
                    columnName = "Incoming",
                    description = "Price breakdown of premium sustainable oak versus synthetic laminates.",
                    tags = "Budget|Sourcing|Materials",
                    aiSummary = "Cost estimation sheet comparing regional suppliers. AI suggests Oak Supplier C provides a 12% lower variance.",
                    aiClass = "Procurement Matrix",
                    aiEntities = "Total Estimate: €14,800, Options Listed: 3 Suppliers, Active Currency: EUR",
                    version = 1,
                    originalFolder = "Desktop/Drafts/Procurement"
                )
            )

            dao.insertCard(
                FileBoardCard(
                    boardId = proj1Id,
                    fileName = "facade_current_survey.jpg",
                    fileSize = "12.4 MB",
                    fileType = "IMAGE",
                    columnName = "Incoming",
                    description = "High-resolution photographic capture of existing exterior paint and mortar cracking.",
                    tags = "SitePhoto|Survey",
                    aiSummary = "Visual scan highlighting micro-fissure patterns along the facade brickwork. Automated annotation suggests mortar patching.",
                    aiClass = "Condition Assessment Photograph",
                    aiEntities = "Scale: 1:1, Camera: Sony IMX sensor, Damage Level: Moderate",
                    version = 1,
                    originalFolder = "MobileUploads/SiteSurvey"
                )
            )

            // Seed Project 2: Legal Case & NDA Workflow B2B Segment
            val proj2Id = dao.insertProject(
                BoardProject(
                    name = "Series-A Acquisition NDAs",
                    vertical = "Legal Case Workflows",
                    description = "SLA, mutual non-disclosure, and intellectual property protection audits for investment round.",
                    storageUsed = "4.2 MB"
                )
            ).toInt()

            dao.insertCard(
                FileBoardCard(
                    boardId = proj2Id,
                    fileName = "mutual_nda_lead_investor.pdf",
                    fileSize = "1.8 MB",
                    fileType = "CONTRACT",
                    columnName = "Reviewing",
                    description = "Bilateral NDA with potential lead VC. Standard penalty terms included.",
                    tags = "Legal|NDA|Series-A",
                    aiSummary = "Mutual confidentiality agreement. Parsed indemnity cap: $1,000,000. Under review for IP ownership waiver additions.",
                    aiClass = "Bilateral Trust & IP NDA",
                    aiEntities = "Party A: Vertex Capital, Party B: FileBoard Inc., Jurisdiction: State of Delaware",
                    version = 3,
                    originalFolder = "SecureRoom/SeriesA/Legal",
                    isFavorite = true,
                    duplicateWarning = "Matches 98.4% with template_mutual_nda.pdf in Shared Storage"
                )
            )

            dao.insertCard(
                FileBoardCard(
                    boardId = proj2Id,
                    fileName = "pre_funding_audit_memorandum.pdf",
                    fileSize = "2.4 MB",
                    fileType = "RESEARCH",
                    columnName = "Approved",
                    description = "External auditor compliance checklist for cap-table, employee option pools, and existing licenses.",
                    tags = "Audit|Memo|Finance",
                    aiSummary = "Exhaustive legal opinion concluding zero outstanding security litigation. Identified clean IP chain of custody.",
                    aiClass = "Legal Counsel Opinion Draft",
                    aiEntities = "Firm: Taylor & LLP, Cap Table Discrepancy: None, Risk Rating: Low",
                    version = 1,
                    originalFolder = "SecureRoom/SeriesA/Audit"
                )
            )

            // Seed Project 3: Creative Video Agency & Video Production
            val proj3Id = dao.insertProject(
                BoardProject(
                    name = "Summer Ad Campaign Promo",
                    vertical = "Video Production Studio",
                    description = "Commercial teaser clip assembly: drafts, background scores, and localized voiceovers.",
                    storageUsed = "512.6 MB"
                )
            ).toInt()

            dao.insertCard(
                FileBoardCard(
                    boardId = proj3Id,
                    fileName = "promo_roughcut_v4.mp4",
                    fileSize = "480.1 MB",
                    fileType = "VIDEO",
                    columnName = "Reviewing",
                    description = "Teaser cuts with added synth soundscapes and corrected visual color grading.",
                    tags = "Video|Clip|v4",
                    aiSummary = "Rough draft clip of length 30s. Waveform detection reports peaks at 00:12. Multi-channel audio is locked.",
                    aiClass = "Commercial Marketing Cut",
                    aiEntities = "Resolution: 4K UHD, Audio Tracks: Stereo, Target Duration: 0:30",
                    version = 4,
                    originalFolder = "NAS/Assets/Promo/Render_Output",
                    isFavorite = true
                )
            )

            dao.insertCard(
                FileBoardCard(
                    boardId = proj3Id,
                    fileName = "voiceover_german_schneider.wav",
                    fileSize = "32.5 MB",
                    fileType = "VIDEO",
                    columnName = "Approved",
                    description = "Voice track speaking German. Clean recording without base environment noise.",
                    tags = "Audio|German",
                    aiSummary = "German voice vocal track. Automated transcript summary: 'The workspace in active flow, built around folders.' Voice clarity score: 98%.",
                    aiClass = "Voiceover Dubbing Track",
                    aiEntities = "Voice Actor: Max S., Bitrate: 24-bit PCM, Noise Gate: Enabled (-48dB)",
                    version = 1,
                    originalFolder = "NAS/Assets/Voiceover"
                )
            )
        }
    }
}
