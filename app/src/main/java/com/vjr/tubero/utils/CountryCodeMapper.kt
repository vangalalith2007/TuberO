package com.vjr.tubero.utils

object CountryCodeMapper {
    
    // Map ISO country codes to country names
    private val countryMap = mapOf(
        "IN" to "India",
        "LK" to "Sri Lanka",
        "ZA" to "Africa" // Note: Africa is a continent, using South Africa as example
    )
    
    // Map ISO country codes to phone prefixes
    private val phoneCodeMap = mapOf(
        "IN" to "+91",
        "LK" to "+94",
        "ZA" to "+27"
    )
    
    /**
     * Get country name from ISO code
     */
    fun getCountryName(isoCode: String): String? {
        return countryMap[isoCode.uppercase()]
    }
    
    /**
     * Get phone code from ISO code
     */
    fun getPhoneCode(isoCode: String): String? {
        return phoneCodeMap[isoCode.uppercase()]
    }
    
    /**
     * Get ISO code from country name
     */
    fun getIsoCode(countryName: String): String? {
        return countryMap.entries.find { it.value.equals(countryName, ignoreCase = true) }?.key
    }
    
    /**
     * Check if country is supported
     */
    fun isCountrySupported(isoCode: String): Boolean {
        return countryMap.containsKey(isoCode.uppercase())
    }
}
