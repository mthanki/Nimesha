package io.github.mthanki.nimesha.engine

/**
 * Curated offline city catalog with exact coordinates and IANA time zones.
 * Enables zero location permissions in Nimesha v0.1.
 */
object CityCatalog {
    val ALL: List<City> = listOf(
        // Gujarat (default first)
        City("ahmedabad", "Ahmedabad", "Gujarat, India", 23.0225, 72.5714, "Asia/Kolkata"),
        City("gandhinagar", "Gandhinagar", "Gujarat, India", 23.2156, 72.6369, "Asia/Kolkata"),
        City("surat", "Surat", "Gujarat, India", 21.1702, 72.8311, "Asia/Kolkata"),
        City("vadodara", "Vadodara", "Gujarat, India", 22.3072, 73.1812, "Asia/Kolkata"),
        City("rajkot", "Rajkot", "Gujarat, India", 22.3039, 70.8022, "Asia/Kolkata"),
        City("bhavnagar", "Bhavnagar", "Gujarat, India", 21.7645, 72.1519, "Asia/Kolkata"),
        City("jamnagar", "Jamnagar", "Gujarat, India", 22.4707, 70.0577, "Asia/Kolkata"),
        City("dwarka", "Dwarka", "Gujarat, India", 22.2442, 68.9685, "Asia/Kolkata"),
        City("somnath", "Somnath", "Gujarat, India", 20.8880, 70.4012, "Asia/Kolkata"),
        City("junagadh", "Junagadh", "Gujarat, India", 21.5222, 70.4579, "Asia/Kolkata"),
        // Major Indian cities & sacred sites
        City("mumbai", "Mumbai", "Maharashtra, India", 19.0760, 72.8777, "Asia/Kolkata"),
        City("pune", "Pune", "Maharashtra, India", 18.5204, 73.8567, "Asia/Kolkata"),
        City("nagpur", "Nagpur", "Maharashtra, India", 21.1458, 79.0882, "Asia/Kolkata"),
        City("nashik", "Nashik", "Maharashtra, India", 19.9975, 73.7898, "Asia/Kolkata"),
        City("delhi", "New Delhi", "Delhi, India", 28.6139, 77.2090, "Asia/Kolkata"),
        City("bengaluru", "Bengaluru", "Karnataka, India", 12.9716, 77.5946, "Asia/Kolkata"),
        City("hyderabad", "Hyderabad", "Telangana, India", 17.3850, 78.4867, "Asia/Kolkata"),
        City("chennai", "Chennai", "Tamil Nadu, India", 13.0827, 80.2707, "Asia/Kolkata"),
        City("madurai", "Madurai", "Tamil Nadu, India", 9.9252, 78.1198, "Asia/Kolkata"),
        City("kochi", "Kochi", "Kerala, India", 9.9312, 76.2673, "Asia/Kolkata"),
        City("thiruvananthapuram", "Thiruvananthapuram", "Kerala, India", 8.5241, 76.9366, "Asia/Kolkata"),
        City("kolkata", "Kolkata", "West Bengal, India", 22.5726, 88.3639, "Asia/Kolkata"),
        City("jaipur", "Jaipur", "Rajasthan, India", 26.9124, 75.7873, "Asia/Kolkata"),
        City("udaipur", "Udaipur", "Rajasthan, India", 24.5854, 73.7125, "Asia/Kolkata"),
        City("jodhpur", "Jodhpur", "Rajasthan, India", 26.2389, 73.0243, "Asia/Kolkata"),
        City("varanasi", "Varanasi", "Uttar Pradesh, India", 25.3176, 82.9739, "Asia/Kolkata"),
        City("ayodhya", "Ayodhya", "Uttar Pradesh, India", 26.7922, 82.1998, "Asia/Kolkata"),
        City("prayagraj", "Prayagraj", "Uttar Pradesh, India", 25.4358, 81.8463, "Asia/Kolkata"),
        City("vrindavan", "Vrindavan", "Uttar Pradesh, India", 27.5806, 77.7006, "Asia/Kolkata"),
        City("haridwar", "Haridwar", "Uttarakhand, India", 29.9457, 78.1642, "Asia/Kolkata"),
        City("rishikesh", "Rishikesh", "Uttarakhand, India", 30.0869, 78.2676, "Asia/Kolkata"),
        City("ujjain", "Ujjain", "Madhya Pradesh, India", 23.1765, 75.7885, "Asia/Kolkata"),
        City("indore", "Indore", "Madhya Pradesh, India", 22.7196, 75.8577, "Asia/Kolkata"),
        City("bhopal", "Bhopal", "Madhya Pradesh, India", 23.2599, 77.4126, "Asia/Kolkata"),
        City("puri", "Puri", "Odisha, India", 19.8135, 85.8312, "Asia/Kolkata"),
        City("tirupati", "Tirupati", "Andhra Pradesh, India", 13.6288, 79.4192, "Asia/Kolkata"),
        City("amritsar", "Amritsar", "Punjab, India", 31.6340, 74.8723, "Asia/Kolkata"),
        City("guwahati", "Guwahati", "Assam, India", 26.1445, 91.7362, "Asia/Kolkata"),
        // Global diaspora cities
        City("london", "London", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
        City("dubai", "Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        City("singapore", "Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        City("tokyo", "Tokyo", "Japan", 35.6762, 139.6503, "Asia/Tokyo"),
        City("sydney", "Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        City("auckland", "Auckland", "New Zealand", -36.8509, 174.7645, "Pacific/Auckland"),
        City("new_york", "New York", "USA", 40.7128, -74.0060, "America/New_York"),
        City("chicago", "Chicago", "USA", 41.8781, -87.6298, "America/Chicago"),
        City("houston", "Houston", "USA", 29.7604, -95.3698, "America/Chicago"),
        City("san_francisco", "San Francisco", "USA", 37.7749, -122.4194, "America/Los_Angeles"),
        City("toronto", "Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
        City("vancouver", "Vancouver", "Canada", 49.2827, -123.1207, "America/Vancouver")
    )

    val DEFAULT_CITY: City = ALL.first()

    fun byId(id: String?): City = ALL.firstOrNull { it.id == id } ?: DEFAULT_CITY

    fun search(query: String): List<City> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return ALL
        return ALL.filter {
            it.name.lowercase().contains(q) || it.region.lowercase().contains(q)
        }
    }
}
