package com.greencare.ui.navigation

object GreenCareRoutes {
    const val DASHBOARD = "dashboard"
    const val COLLECTION = "collection"
    const val PLANT_FORM = "plant_form?plantId={plantId}"
    const val PLANT_DETAIL = "plant_detail/{plantId}"
    const val SPECIES_SEARCH = "species_search"
    const val IDENTIFY = "identify"
    const val CALENDAR = "calendar"
    const val OBSERVATIONS = "observations?plantId={plantId}"
    const val PROBLEMS = "problems?plantId={plantId}"

    fun plantFormRoute(plantId: Long = -1L): String = "plant_form?plantId=$plantId"
    fun plantDetailRoute(plantId: Long): String = "plant_detail/$plantId"
    fun observationsRoute(plantId: Long = -1L): String = "observations?plantId=$plantId"
    fun problemsRoute(plantId: Long = -1L): String = "problems?plantId=$plantId"
}
