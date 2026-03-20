package com.vjr.tubero.utils

object CountryCodeMapper {
    
    // Map ISO country codes to country names
    private val countryMap = mapOf(
        "AF" to "Afghanistan", "AL" to "Albania", "DZ" to "Algeria", "AS" to "American Samoa",
        "AD" to "Andorra", "AO" to "Angola", "AI" to "Anguilla", "AQ" to "Antarctica",
        "AG" to "Antigua and Barbuda", "AR" to "Argentina", "AM" to "Armenia", "AW" to "Aruba",
        "AU" to "Australia", "AT" to "Austria", "AZ" to "Azerbaijan", "BS" to "Bahamas",
        "BH" to "Bahrain", "BD" to "Bangladesh", "BB" to "Barbados", "BY" to "Belarus",
        "BE" to "Belgium", "BZ" to "Belize", "BJ" to "Benin", "BM" to "Bermuda",
        "BT" to "Bhutan", "BO" to "Bolivia", "BA" to "Bosnia and Herzegovina", "BW" to "Botswana",
        "BR" to "Brazil", "BN" to "Brunei", "BG" to "Bulgaria", "BF" to "Burkina Faso",
        "BI" to "Burundi", "KH" to "Cambodia", "CM" to "Cameroon", "CA" to "Canada",
        "CV" to "Cape Verde", "KY" to "Cayman Islands", "CF" to "Central African Republic", "TD" to "Chad",
        "CL" to "Chile", "CN" to "China", "CO" to "Colombia", "KM" to "Comoros",
        "CG" to "Congo", "CD" to "Congo (DRC)", "CK" to "Cook Islands", "CR" to "Costa Rica",
        "CI" to "Ivory Coast", "HR" to "Croatia", "CU" to "Cuba", "CY" to "Cyprus",
        "CZ" to "Czech Republic", "DK" to "Denmark", "DJ" to "Djibouti", "DM" to "Dominica",
        "DO" to "Dominican Republic", "EC" to "Ecuador", "EG" to "Egypt", "SV" to "El Salvador",
        "GQ" to "Equatorial Guinea", "ER" to "Eritrea", "EE" to "Estonia", "ET" to "Ethiopia",
        "FK" to "Falkland Islands", "FO" to "Faroe Islands", "FJ" to "Fiji", "FI" to "Finland",
        "FR" to "France", "GF" to "French Guiana", "PF" to "French Polynesia", "GA" to "Gabon",
        "GM" to "Gambia", "GE" to "Georgia", "DE" to "Germany", "GH" to "Ghana",
        "GI" to "Gibraltar", "GR" to "Greece", "GL" to "Greenland", "GD" to "Grenada",
        "GP" to "Guadeloupe", "GU" to "Guam", "GT" to "Guatemala", "GN" to "Guinea",
        "GW" to "Guinea-Bissau", "GY" to "Guyana", "HT" to "Haiti", "HN" to "Honduras",
        "HK" to "Hong Kong", "HU" to "Hungary", "IS" to "Iceland", "IN" to "India",
        "ID" to "Indonesia", "IR" to "Iran", "IQ" to "Iraq", "IE" to "Ireland",
        "IL" to "Israel", "IT" to "Italy", "JM" to "Jamaica", "JP" to "Japan",
        "JO" to "Jordan", "KZ" to "Kazakhstan", "KE" to "Kenya", "KI" to "Kiribati",
        "KP" to "North Korea", "KR" to "South Korea", "KW" to "Kuwait", "KG" to "Kyrgyzstan",
        "LA" to "Laos", "LV" to "Latvia", "LB" to "Lebanon", "LS" to "Lesotho",
        "LR" to "Liberia", "LY" to "Libya", "LI" to "Liechtenstein", "LT" to "Lithuania",
        "LU" to "Luxembourg", "MO" to "Macau", "MK" to "Macedonia", "MG" to "Madagascar",
        "MW" to "Malawi", "MY" to "Malaysia", "MV" to "Maldives", "ML" to "Mali",
        "MT" to "Malta", "MH" to "Marshall Islands", "MQ" to "Martinique", "MR" to "Mauritania",
        "MU" to "Mauritius", "YT" to "Mayotte", "MX" to "Mexico", "FM" to "Micronesia",
        "MD" to "Moldova", "MC" to "Monaco", "MN" to "Mongolia", "ME" to "Montenegro",
        "MS" to "Montserrat", "MA" to "Morocco", "MZ" to "Mozambique", "MM" to "Myanmar",
        "NA" to "Namibia", "NR" to "Nauru", "NP" to "Nepal", "NL" to "Netherlands",
        "NC" to "New Caledonia", "NZ" to "New Zealand", "NI" to "Nicaragua", "NE" to "Niger",
        "NG" to "Nigeria", "NU" to "Niue", "NF" to "Norfolk Island", "MP" to "Northern Mariana Islands",
        "NO" to "Norway", "OM" to "Oman", "PK" to "Pakistan", "PW" to "Palau",
        "PS" to "Palestine", "PA" to "Panama", "PG" to "Papua New Guinea", "PY" to "Paraguay",
        "PE" to "Peru", "PH" to "Philippines", "PN" to "Pitcairn Islands", "PL" to "Poland",
        "PT" to "Portugal", "PR" to "Puerto Rico", "QA" to "Qatar", "RE" to "Reunion",
        "RO" to "Romania", "RU" to "Russia", "RW" to "Rwanda", "SH" to "Saint Helena",
        "KN" to "Saint Kitts and Nevis", "LC" to "Saint Lucia", "PM" to "Saint Pierre and Miquelon", "VC" to "Saint Vincent and the Grenadines",
        "WS" to "Samoa", "SM" to "San Marino", "ST" to "Sao Tome and Principe", "SA" to "Saudi Arabia",
        "SN" to "Senegal", "RS" to "Serbia", "SC" to "Seychelles", "SL" to "Sierra Leone",
        "SG" to "Singapore", "SK" to "Slovakia", "SI" to "Slovenia", "SB" to "Solomon Islands",
        "SO" to "Somalia", "ZA" to "South Africa", "GS" to "South Georgia and the South Sandwich Islands", "ES" to "Spain",
        "LK" to "Sri Lanka", "SD" to "Sudan", "SR" to "Suriname", "SJ" to "Svalbard and Jan Mayen",
        "SZ" to "Swaziland", "SE" to "Sweden", "CH" to "Switzerland", "SY" to "Syria",
        "TW" to "Taiwan", "TJ" to "Tajikistan", "TZ" to "Tanzania", "TH" to "Thailand",
        "TL" to "Timor-Leste", "TG" to "Togo", "TK" to "Tokelau", "TO" to "Tonga",
        "TT" to "Trinidad and Tobago", "TN" to "Tunisia", "TR" to "Turkey", "TM" to "Turkmenistan",
        "TC" to "Turks and Caicos Islands", "TV" to "Tuvalu", "UG" to "Uganda", "UA" to "Ukraine",
        "AE" to "United Arab Emirates", "GB" to "United Kingdom", "US" to "United States", "UY" to "Uruguay",
        "UZ" to "Uzbekistan", "VU" to "Vanuatu", "VA" to "Vatican City", "VE" to "Venezuela",
        "VN" to "Vietnam", "VG" to "British Virgin Islands", "VI" to "U.S. Virgin Islands", "WF" to "Wallis and Futuna",
        "EH" to "Western Sahara", "YE" to "Yemen", "ZM" to "Zambia", "ZW" to "Zimbabwe"
    )

    // Map ISO country codes to phone prefixes
    private val phoneCodeMap = mapOf(
        "AF" to "+93", "AL" to "+355", "DZ" to "+213", "AS" to "+1", "AD" to "+376",
        "AO" to "+244", "AI" to "+1", "AG" to "+1", "AR" to "+54", "AM" to "+374",
        "AW" to "+297", "AU" to "+61", "AT" to "+43", "AZ" to "+994", "BS" to "+1",
        "BH" to "+973", "BD" to "+880", "BB" to "+1", "BY" to "+375", "BE" to "+32",
        "BZ" to "+501", "BJ" to "+229", "BM" to "+1", "BT" to "+975", "BO" to "+591",
        "BA" to "+387", "BW" to "+267", "BR" to "+55", "BN" to "+673", "BG" to "+359",
        "BF" to "+226", "BI" to "+257", "KH" to "+855", "CM" to "+237", "CA" to "+1",
        "CV" to "+238", "KY" to "+1", "CF" to "+236", "TD" to "+235", "CL" to "+56",
        "CN" to "+86", "CO" to "+57", "KM" to "+269", "CG" to "+242", "CD" to "+243",
        "CK" to "+682", "CR" to "+506", "CI" to "+225", "HR" to "+385", "CU" to "+53",
        "CY" to "+357", "CZ" to "+420", "DK" to "+45", "DJ" to "+253", "DM" to "+1",
        "DO" to "+1", "EC" to "+593", "EG" to "+20", "SV" to "+503", "GQ" to "+240",
        "ER" to "+291", "EE" to "+372", "ET" to "+251", "FK" to "+500", "FO" to "+298",
        "FJ" to "+679", "FI" to "+358", "FR" to "+33", "GF" to "+594", "PF" to "+689",
        "GA" to "+241", "GM" to "+220", "GE" to "+995", "DE" to "+49", "GH" to "+233",
        "GI" to "+350", "GR" to "+30", "GL" to "+299", "GD" to "+1", "GP" to "+590",
        "GU" to "+1", "GT" to "+502", "GN" to "+224", "GW" to "+245", "GY" to "+592",
        "HT" to "+509", "HN" to "+504", "HK" to "+852", "HU" to "+36", "IS" to "+354",
        "IN" to "+91", "ID" to "+62", "IR" to "+98", "IQ" to "+964", "IE" to "+353",
        "IL" to "+972", "IT" to "+39", "JM" to "+1", "JP" to "+81", "JO" to "+962",
        "KZ" to "+7", "KE" to "+254", "KI" to "+686", "KP" to "+850", "KR" to "+82",
        "KW" to "+965", "KG" to "+996", "LA" to "+856", "LV" to "+371", "LB" to "+961",
        "LS" to "+266", "LR" to "+231", "LY" to "+218", "LI" to "+423", "LT" to "+370",
        "LU" to "+352", "MO" to "+853", "MK" to "+389", "MG" to "+261", "MW" to "+265",
        "MY" to "+60", "MV" to "+960", "ML" to "+223", "MT" to "+356", "MH" to "+692",
        "MQ" to "+596", "MR" to "+222", "MU" to "+230", "YT" to "+262", "MX" to "+52",
        "FM" to "+691", "MD" to "+373", "MC" to "+377", "MN" to "+976", "ME" to "+382",
        "MS" to "+1", "MA" to "+212", "MZ" to "+258", "MM" to "+95", "NA" to "+264",
        "NR" to "+674", "NP" to "+977", "NL" to "+31", "NC" to "+687", "NZ" to "+64",
        "NI" to "+505", "NE" to "+227", "NG" to "+234", "NU" to "+683", "NF" to "+672",
        "MP" to "+1", "NO" to "+47", "OM" to "+968", "PK" to "+92", "PW" to "+680",
        "PS" to "+970", "PA" to "+507", "PG" to "+675", "PY" to "+595", "PE" to "+51",
        "PH" to "+63", "PL" to "+48", "PT" to "+351", "PR" to "+1", "QA" to "+974",
        "RE" to "+262", "RO" to "+40", "RU" to "+7", "RW" to "+250", "SH" to "+290",
        "KN" to "+1", "LC" to "+1", "PM" to "+508", "VC" to "+1", "WS" to "+685",
        "SM" to "+378", "ST" to "+239", "SA" to "+966", "SN" to "+221", "RS" to "+381",
        "SC" to "+248", "SL" to "+232", "SG" to "+65", "SK" to "+421", "SI" to "+386",
        "SB" to "+677", "SO" to "+252", "ZA" to "+27", "ES" to "+34", "LK" to "+94",
        "SD" to "+249", "SR" to "+597", "SZ" to "+268", "SE" to "+46", "CH" to "+41",
        "SY" to "+963", "TW" to "+886", "TJ" to "+992", "TZ" to "+255", "TH" to "+66",
        "TL" to "+670", "TG" to "+228", "TK" to "+690", "TO" to "+676", "TT" to "+1",
        "TN" to "+216", "TR" to "+90", "TM" to "+993", "TC" to "+1", "TV" to "+688",
        "UG" to "+256", "UA" to "+380", "AE" to "+971", "GB" to "+44", "US" to "+1",
        "UY" to "+598", "UZ" to "+998", "VU" to "+678", "VA" to "+379", "VE" to "+58",
        "VN" to "+84", "VG" to "+1", "VI" to "+1", "WF" to "+681", "YE" to "+967",
        "ZM" to "+260", "ZW" to "+263"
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
     * Get all countries with their ISO codes, keyed by "Country Name (+Code)"
     */
    fun getCountryDisplayNameToIsoMap(): Map<String, String> {
        return countryMap.map { (iso, name) ->
            val code = phoneCodeMap[iso] ?: ""
            "$name ($code)" to iso
        }.toMap()
    }

    /**
     * Get ISO code from phone code (Note: may return first match for shared codes like +1)
     */
    fun getIsoCodeFromPhoneCode(phoneCode: String): String? {
        return phoneCodeMap.entries.find { it.value == phoneCode }?.key
    }

    /**
     * Check if country is supported
     */
    fun isCountrySupported(isoCode: String): Boolean {
        return countryMap.containsKey(isoCode.uppercase())
    }
}
