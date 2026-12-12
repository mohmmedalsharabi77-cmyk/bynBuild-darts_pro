package com.example.ui.localization

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.ai.AiDifficulty
import com.example.database.AchievementIds
import com.example.game.GameMode
import com.example.settings.AppLanguage
import com.example.settings.GraphicsQuality

data class AppStrings(
    val appTitle: String,
    val subtitleHero: String,
    val offlineBadge: String,
    val quickStats: String,
    val matchesLabel: String,
    val winsLabel: String,
    val avgLabel: String,
    val selectMode: String,
    val modeVsAi: String,
    val modeVsAiDesc: String,
    val modeLocal2P: String,
    val modeLocal2PDesc: String,
    val mode301: String,
    val mode301Desc: String,
    val mode501: String,
    val mode501Desc: String,
    val modeHighScore: String,
    val modeHighScoreDesc: String,
    val modePractice: String,
    val modePracticeDesc: String,
    val modeTournament: String,
    val modeTournamentDesc: String,
    val aiEasy: String,
    val aiMedium: String,
    val aiPro: String,
    val setupMatch: String,
    val player1Name: String,
    val player2Name: String,
    val aiDifficultyLabel: String,
    val startingPointsLabel: String,
    val startMatch: String,
    val cancel: String,
    val roundLabel: String,
    val turnLabel: String,
    val pullToThrowHint: String,
    val powerLabel: String,
    val aiThinking: String,
    val checkoutLabel: String,
    val bustCallout: String,
    val bullseyeCallout: String,
    val triple180Callout: String,
    val winnerTitle: String,
    val loserTitle: String,
    val finalScoreLabel: String,
    val threeDartAvgLabel: String,
    val highestTurnLabel: String,
    val dartsThrownLabel: String,
    val rematch: String,
    val nextMatch: String,
    val backHome: String,
    val clearBoard: String,
    val zoomBoard: String,
    val statsTitle: String,
    val tabLeaderboard: String,
    val tabHistory: String,
    val tabAchievements: String,
    val noDataYet: String,
    val tournamentTitle: String,
    val playersCountLabel: String,
    val createBracket: String,
    val resetBracket: String,
    val playMatch: String,
    val quarterfinal: String,
    val semifinal: String,
    val finalRound: String,
    val championBanner: String,
    val humanLabel: String,
    val aiLabel: String,
    val settingsTitle: String,
    val languageLabel: String,
    val soundEffectsLabel: String,
    val volumeLabel: String,
    val vibrationLabel: String,
    val trajectoryGuideLabel: String,
    val trajectoryGuideDesc: String,
    val graphicsQualityLabel: String,
    val qualityLow: String,
    val qualityMedium: String,
    val qualityHigh: String,
    val clearHistoryButton: String,
    val clearHistoryConfirm: String,
    val doubleOutRuleHint: String
) {
    fun modeTitle(mode: GameMode): String = when (mode) {
        GameMode.VS_AI -> modeVsAi
        GameMode.LOCAL_2P -> modeLocal2P
        GameMode.PRACTICE -> modePractice
        GameMode.MODE_301 -> mode301
        GameMode.MODE_501 -> mode501
        GameMode.HIGH_SCORE -> modeHighScore
        GameMode.TOURNAMENT -> modeTournament
    }

    fun difficultyLabel(diff: AiDifficulty): String = when (diff) {
        AiDifficulty.EASY -> aiEasy
        AiDifficulty.MEDIUM -> aiMedium
        AiDifficulty.PRO -> aiPro
    }

    fun qualityLabel(q: GraphicsQuality): String = when (q) {
        GraphicsQuality.LOW -> qualityLow
        GraphicsQuality.MEDIUM -> qualityMedium
        GraphicsQuality.HIGH -> qualityHigh
    }

    fun achievementTitle(id: String, isAr: Boolean): String = when (id) {
        AchievementIds.FIRST_MATCH -> if (isAr) "أول مباراة" else "First Match"
        AchievementIds.FIRST_BULLSEYE -> if (isAr) "صياد المركز" else "Bullseye Hunter"
        AchievementIds.CLUB_180 -> if (isAr) "نادي الـ 180" else "180 Club"
        AchievementIds.HIGH_CHECKOUT_100 -> if (isAr) "إنهاء +100" else "Ton+ Checkout"
        AchievementIds.AI_PRO_SLAYER -> if (isAr) "قاهر المحترف" else "Pro AI Slayer"
        AchievementIds.HIGH_SCORE_800 -> if (isAr) "الهداف الذهبي" else "800+ High Scorer"
        AchievementIds.TOURNAMENT_CHAMP -> if (isAr) "بطل البطولة" else "Tournament Champion"
        AchievementIds.VETERAN_10_WINS -> if (isAr) "مخضرم الانتصارات" else "10 Wins Veteran"
        else -> id
    }

    fun achievementDesc(id: String, isAr: Boolean): String = when (id) {
        AchievementIds.FIRST_MATCH -> if (isAr) "أكمل مباراتك الأولى" else "Complete your first match"
        AchievementIds.FIRST_BULLSEYE -> if (isAr) "أصب مركز الهدف (25 أو 50)" else "Hit the Bullseye (25 or 50)"
        AchievementIds.CLUB_180 -> if (isAr) "سجل 180 نقطة في جولة واحدة" else "Score 180 in a single 3-dart turn"
        AchievementIds.HIGH_CHECKOUT_100 -> if (isAr) "أنهِ مباراة بإنهاء 100 نقطة أو أكثر" else "Checkout 100+ points with a Double"
        AchievementIds.AI_PRO_SLAYER -> if (isAr) "اهزم الذكاء الاصطناعي المحترف" else "Defeat the Pro AI opponent"
        AchievementIds.HIGH_SCORE_800 -> if (isAr) "حقق 800 نقطة في تحدي أعلى نتيجة" else "Reach 800+ points in High Score mode"
        AchievementIds.TOURNAMENT_CHAMP -> if (isAr) "تُوّج بلقب بطولة محلية" else "Win a local tournament bracket"
        AchievementIds.VETERAN_10_WINS -> if (isAr) "حقق 10 انتصارات إجمالاً" else "Win 10 total matches"
        else -> ""
    }
}

val EnglishStrings = AppStrings(
    appTitle = "DARTS PRO",
    subtitleHero = "3D Championship Precision",
    offlineBadge = "100% Offline • No Account Needed",
    quickStats = "Career Overview",
    matchesLabel = "Matches",
    winsLabel = "Wins",
    avgLabel = "3-Dart Avg",
    selectMode = "Game Modes",
    modeVsAi = "Player vs AI",
    modeVsAiDesc = "Challenge Easy, Medium, or Pro AI",
    modeLocal2P = "2 Players Local",
    modeLocal2PDesc = "Pass & play head-to-head on one device",
    mode301 = "301 Challenge",
    mode301Desc = "Fast countdown with Double Out finish",
    mode501 = "501 Challenge",
    mode501Desc = "Official championship rules & Double Out",
    modeHighScore = "High Score",
    modeHighScoreDesc = "10 rounds (30 darts) maximum points",
    modePractice = "Open Practice",
    modePracticeDesc = "Free throw training with full trajectory",
    modeTournament = "Local Tournament",
    modeTournamentDesc = "4 or 8 player knockout bracket",
    aiEasy = "Easy",
    aiMedium = "Medium",
    aiPro = "Pro",
    setupMatch = "Match Setup",
    player1Name = "Player 1 Name",
    player2Name = "Player 2 Name",
    aiDifficultyLabel = "AI Difficulty",
    startingPointsLabel = "Starting Score",
    startMatch = "Start Match",
    cancel = "Cancel",
    roundLabel = "Round",
    turnLabel = "Turn",
    pullToThrowHint = "Touch & drag down to aim, release to throw",
    powerLabel = "Power",
    aiThinking = "AI aiming...",
    checkoutLabel = "Checkout",
    bustCallout = "BUST!",
    bullseyeCallout = "BULLSEYE!",
    triple180Callout = "180 MAXIMUM!",
    winnerTitle = "Victory!",
    loserTitle = "Match Complete",
    finalScoreLabel = "Final Score",
    threeDartAvgLabel = "3-Dart Avg",
    highestTurnLabel = "Best Turn",
    dartsThrownLabel = "Darts",
    rematch = "Rematch",
    nextMatch = "Next Bracket Match",
    backHome = "Home",
    clearBoard = "Clear Darts",
    zoomBoard = "Zoom",
    statsTitle = "Stats & Achievements",
    tabLeaderboard = "Players",
    tabHistory = "History",
    tabAchievements = "Badges",
    noDataYet = "Play a match to record statistics",
    tournamentTitle = "Local Tournament",
    playersCountLabel = "Bracket Size",
    createBracket = "Start Tournament",
    resetBracket = "New Tournament",
    playMatch = "Play Match",
    quarterfinal = "Quarterfinals",
    semifinal = "Semifinals",
    finalRound = "Grand Final",
    championBanner = "Tournament Champion",
    humanLabel = "Human",
    aiLabel = "AI",
    settingsTitle = "Settings",
    languageLabel = "Language",
    soundEffectsLabel = "Sound Effects",
    volumeLabel = "Volume",
    vibrationLabel = "Vibration Feedback",
    trajectoryGuideLabel = "Trajectory Guide",
    trajectoryGuideDesc = "Show 3D arc & landing ring while aiming",
    graphicsQualityLabel = "3D Graphics Quality",
    qualityLow = "Low (Battery Saver)",
    qualityMedium = "Medium (Balanced)",
    qualityHigh = "High (60 FPS Ultra)",
    clearHistoryButton = "Clear Match History",
    clearHistoryConfirm = "Match history cleared",
    doubleOutRuleHint = "Double Out"
)

val ArabicStrings = AppStrings(
    appTitle = "DARTS PRO",
    subtitleHero = "دقة البطولات ثلاثية الأبعاد",
    offlineBadge = "تعمل دون إنترنت بالكامل • بدون حساب",
    quickStats = "ملخص المسيرة",
    matchesLabel = "المباريات",
    winsLabel = "الانتصارات",
    avgLabel = "معدل 3 أسهم",
    selectMode = "أوضاع اللعب",
    modeVsAi = "لاعب ضد الكمبيوتر",
    modeVsAiDesc = "تحدَّ الذكاء الاصطناعي (سهل، متوسط، محترف)",
    modeLocal2P = "لاعبان على هاتف واحد",
    modeLocal2PDesc = "تنافس مباشر بالتناوب على نفس الجهاز",
    mode301 = "تحدي 301",
    mode301Desc = "عد تنازلي سريع مع قاعدة Double Out",
    mode501 = "تحدي 501",
    mode501Desc = "قوانين البطولات الرسمية وقاعدة Double Out",
    modeHighScore = "تحدي أعلى نتيجة",
    modeHighScoreDesc = "10 جولات (30 سهماً) لجمع أكبر مجموع",
    modePractice = "التدريب المفتوح",
    modePracticeDesc = "رمي حر لتحسين التصويب وتتبع المسار",
    modeTournament = "البطولات المحلية",
    modeTournamentDesc = "بطولة إقصائية من 4 أو 8 لاعبين",
    aiEasy = "سهل",
    aiMedium = "متوسط",
    aiPro = "محترف",
    setupMatch = "إعداد المباراة",
    player1Name = "اسم اللاعب الأول",
    player2Name = "اسم اللاعب الثاني",
    aiDifficultyLabel = "مستوى الذكاء الاصطناعي",
    startingPointsLabel = "رصيد البداية",
    startMatch = "بدء المباراة",
    cancel = "إلغاء",
    roundLabel = "الجولة",
    turnLabel = "دور",
    pullToThrowHint = "المس السهم واسحب للأسفل للتصويب ثم ارفع إصبعك للرمي",
    powerLabel = "القوة",
    aiThinking = "الخصم يصوّب...",
    checkoutLabel = "الإنهاء",
    bustCallout = "تجاوز! (BUST)",
    bullseyeCallout = "إصابة المركز!",
    triple180Callout = "180 نقطة كاملة!",
    winnerTitle = "فوز مستحق!",
    loserTitle = "انتهت المباراة",
    finalScoreLabel = "النتيجة النهائية",
    threeDartAvgLabel = "معدل 3 أسهم",
    highestTurnLabel = "أعلى جولة",
    dartsThrownLabel = "الأسهم",
    rematch = "إعادة المباراة",
    nextMatch = "المباراة التالية في البطولة",
    backHome = "الرئيسية",
    clearBoard = "تفريغ اللوحة",
    zoomBoard = "تقريب",
    statsTitle = "الإحصائيات والإنجازات",
    tabLeaderboard = "اللاعبون",
    tabHistory = "السجل",
    tabAchievements = "الإنجازات",
    noDataYet = "العب مباراة لتسجيل الإحصائيات",
    tournamentTitle = "البطولة المحلية",
    playersCountLabel = "عدد اللاعبين",
    createBracket = "إنشاء البطولة",
    resetBracket = "بطولة جديدة",
    playMatch = "بدء المواجهة",
    quarterfinal = "ربع النهائي",
    semifinal = "نصف النهائي",
    finalRound = "النهائي الكبير",
    championBanner = "بطل البطولة",
    humanLabel = "لاعب",
    aiLabel = "ذكاء",
    settingsTitle = "الإعدادات",
    languageLabel = "اللغة",
    soundEffectsLabel = "المؤثرات الصوتية",
    volumeLabel = "مستوى الصوت",
    vibrationLabel = "الاهتزاز عند الإصابة",
    trajectoryGuideLabel = "مؤشر مسار السهم",
    trajectoryGuideDesc = "عرض المسار ثلاثي الأبعاد وحلقة الهبوط أثناء التصويب",
    graphicsQualityLabel = "جودة الرسوميات ثلاثية الأبعاد",
    qualityLow = "منخفضة (توفير البطارية)",
    qualityMedium = "متوسطة (متوازنة)",
    qualityHigh = "عالية (60 إطاراً)",
    clearHistoryButton = "مسح سجل المباريات",
    clearHistoryConfirm = "تم مسح سجل المباريات",
    doubleOutRuleHint = "Double Out"
)

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.AR) ArabicStrings else EnglishStrings

val LocalAppStrings = staticCompositionLocalOf { EnglishStrings }
