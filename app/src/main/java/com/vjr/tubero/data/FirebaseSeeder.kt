package com.vjr.tubero.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.IOException

class FirebaseSeeder(private val context: Context) {

    private val db = FirebaseFirestore.getInstance()
    private val gson = Gson()
    private val TAG = "FirebaseSeeder"

    data class SeedData(
        val machinery_types: List<MachineryType>,
        val machinery_variants: List<MachineryVariant>,
        val operators: List<Operator>,
        val inventory: List<Inventory>,
        val alerts: List<Alert>,
        val operator_alerts: List<OperatorAlert>,
        val customers: List<Customer>,
        val call_logs: List<CallLog>
    )

    fun seedData(onComplete: (Boolean, String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jsonString = readJsonFromAssetOrFile()
                if (jsonString == null) {
                    onComplete(false, "Could not find firebase_seed_data.json")
                    return@launch
                }

                val seedData = gson.fromJson(jsonString, SeedData::class.java)

                Log.d(TAG, "Starting seeding process...")

                uploadCollection("machinery_types", seedData.machinery_types)
                uploadCollection("machinery_variants", seedData.machinery_variants)
                uploadCollection("operators", seedData.operators)
                uploadCollection("inventory", seedData.inventory)
                uploadCollection("alerts", seedData.alerts)
                uploadCollection("operator_alerts", seedData.operator_alerts)
                uploadCollection("customers", seedData.customers)
                uploadCollection("call_logs", seedData.call_logs)

                Log.d(TAG, "Seeding completed successfully!")
                onComplete(true, "Seeding completed successfully!")

            } catch (e: Exception) {
                Log.e(TAG, "Error seeding data", e)
                onComplete(false, "Error: ${e.message}")
            }
        }
    }

    private fun readJsonFromAssetOrFile(): String? {
        // Try reading from file in project root (for development/emulator access if pushed)
        // Note: In a real app, this would be an asset. For this specific task, we look for the file 
        // that was moved to the project directory. 
        // Since we can't easily access project root files from the app at runtime without permission,
        // we will assume for this specific debug task that the user might want to put it in assets 
        // or we read it from a hardcoded path if possible (unlikely on Android).
        
        // BEST APPROACH FOR THIS CONTEXT: 
        // Since the file is in `c:\Dec\monolith\firebase_seed_data.json`, 
        // we can't read that path from the Android device/emulator directly.
        // We should probably have asked the user to put it in `assets`.
        // However, since I have the content, I will EMBED it here to make it work 100%.
        // This is safer than relying on file system permissions on the device.
        
        return """
{
    "machinery_types": [
        {
            "id": "T001",
            "name": "Tractor",
            "country": "India"
        },
        {
            "id": "T002",
            "name": "Combine Harvester",
            "country": "India"
        },
        {
            "id": "T003",
            "name": "Rotavator/Tiller",
            "country": "India"
        },
        {
            "id": "T004",
            "name": "Seeder/Planter",
            "country": "India"
        },
        {
            "id": "T005",
            "name": "Plough / Harrow",
            "country": "India"
        },
        {
            "id": "T006",
            "name": "Sprayer",
            "country": "India"
        },
        {
            "id": "T007",
            "name": "Baler",
            "country": "India"
        },
        {
            "id": "T008",
            "name": "Excavator",
            "country": "India"
        },
        {
            "id": "T009",
            "name": "Backhoe Loader",
            "country": "India"
        },
        {
            "id": "T010",
            "name": "Wheel Loader",
            "country": "India"
        },
        {
            "id": "T011",
            "name": "Bulldozer",
            "country": "India"
        },
        {
            "id": "T012",
            "name": "Motor Grader",
            "country": "India"
        },
        {
            "id": "T013",
            "name": "Crane",
            "country": "India"
        },
        {
            "id": "T014",
            "name": "Concrete Mixer",
            "country": "India"
        },
        {
            "id": "T015",
            "name": "Road Roller / Compactor",
            "country": "India"
        },
        {
            "id": "T016",
            "name": "Forklift",
            "country": "India"
        },
        {
            "id": "T017",
            "name": "Drone",
            "country": "India"
        }
    ],
    "machinery_variants": [
        {
            "id": "V001",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "Yuvraj 215 NXT",
            "capacity_value": "15 HP",
            "capacity_class": "low"
        },
        {
            "id": "V002",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "JIVO 225 DI",
            "capacity_value": "20 HP, 750 kg lift",
            "capacity_class": "low"
        },
        {
            "id": "V003",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "265 DI XP Plus",
            "capacity_value": "33 HP, 1500 kg lift",
            "capacity_class": "medium"
        },
        {
            "id": "V004",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "OJA 3140",
            "capacity_value": "40 HP",
            "capacity_class": "medium"
        },
        {
            "id": "V005",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "575 DI XP Plus",
            "capacity_value": "47 HP, 1800 kg lift",
            "capacity_class": "medium"
        },
        {
            "id": "V006",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "ARJUN 555 DI",
            "capacity_value": "50 HP",
            "capacity_class": "medium"
        },
        {
            "id": "V007",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "NOVO 605 DI PP",
            "capacity_value": "60 HP",
            "capacity_class": "high"
        },
        {
            "id": "V008",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "NOVO 755 DI PP 4WD",
            "capacity_value": "74 HP, 2900 kg lift",
            "capacity_class": "high"
        },
        {
            "id": "V009",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "EarthMaster SX Smart 50",
            "capacity_value": "49.2 HP, 7580 kg operating weight",
            "capacity_class": "medium"
        },
        {
            "id": "V010",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "EarthMaster SX IV / VX",
            "capacity_value": "74 HP, ~7580 kg operating weight",
            "capacity_class": "high"
        },
        {
            "id": "V011",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "EarthMaster SXL",
            "capacity_value": "74 HP, 7864 kg operating weight",
            "capacity_class": "high"
        },
        {
            "id": "V012",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "G75 Smart",
            "capacity_value": "74 HP, 7160 kg operating weight",
            "capacity_class": "high"
        },
        {
            "id": "V013",
            "type_id": "T001",
            "make": "Mahindra",
            "model": "G9075 / G9595",
            "capacity_value": "74–95 HP, ~9000 kg operating weight",
            "capacity_class": "high"
        },
        {
            "id": "V014",
            "type_id": "T001",
            "make": "John Deere",
            "model": "3036E",
            "capacity_value": "36 HP, 910 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V015",
            "type_id": "T001",
            "make": "John Deere",
            "model": "5105",
            "capacity_value": "40 HP, 1600 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V016",
            "type_id": "T001",
            "make": "John Deere",
            "model": "5045D PowerPro",
            "capacity_value": "46 HP, 1600 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V017",
            "type_id": "T001",
            "make": "John Deere",
            "model": "5050D",
            "capacity_value": "50 HP, 1600 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V018",
            "type_id": "T001",
            "make": "John Deere",
            "model": "5310 PowerTech",
            "capacity_value": "57 HP, 2000–2500 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V019",
            "type_id": "T001",
            "make": "John Deere",
            "model": "5405 PowerTech",
            "capacity_value": "63 HP, 2000–2500 kg",
            "capacity_class": "high"
        },
        {
            "id": "V020",
            "type_id": "T001",
            "make": "John Deere",
            "model": "6120B",
            "capacity_value": "120 HP, 3650 kg",
            "capacity_class": "high"
        },
        {
            "id": "V021",
            "type_id": "T001",
            "make": "Sonalika",
            "model": "GT 26",
            "capacity_value": "26 HP, 850 kg",
            "capacity_class": "low"
        },
        {
            "id": "V022",
            "type_id": "T001",
            "make": "Sonalika",
            "model": "DI 30 Baagban",
            "capacity_value": "30 HP, 1336 kg",
            "capacity_class": "low"
        },
        {
            "id": "V023",
            "type_id": "T001",
            "make": "Sonalika",
            "model": "DI 745 III",
            "capacity_value": "45 HP, 2000 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V024",
            "type_id": "T001",
            "make": "Sonalika",
            "model": "DI 50 Sikander",
            "capacity_value": "52 HP, 2200 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V025",
            "type_id": "T001",
            "make": "Sonalika",
            "model": "Tiger DI 60",
            "capacity_value": "60 HP, 2200 kg",
            "capacity_class": "high"
        },
        {
            "id": "V026",
            "type_id": "T001",
            "make": "Sonalika",
            "model": "Worldtrac 90 4WD",
            "capacity_value": "90 HP, 2500 kg",
            "capacity_class": "high"
        },
        {
            "id": "V027",
            "type_id": "T001",
            "make": "Farmtrac",
            "model": "Atom 26",
            "capacity_value": "26 HP",
            "capacity_class": "low"
        },
        {
            "id": "V028",
            "type_id": "T001",
            "make": "Powertrac",
            "model": "434 DS",
            "capacity_value": "35 HP, 1600 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V029",
            "type_id": "T001",
            "make": "Farmtrac",
            "model": "XP-41 Champion",
            "capacity_value": "41 HP, 1800 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V030",
            "type_id": "T001",
            "make": "Powertrac",
            "model": "Euro 45 Plus",
            "capacity_value": "47 HP",
            "capacity_class": "medium"
        },
        {
            "id": "V031",
            "type_id": "T001",
            "make": "Farmtrac",
            "model": "60 PowerMaxx",
            "capacity_value": "55 HP, 2500 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V032",
            "type_id": "T001",
            "make": "Powertrac",
            "model": "Euro 60",
            "capacity_value": "60 HP, 1800 kg",
            "capacity_class": "high"
        },
        {
            "id": "V033",
            "type_id": "T001",
            "make": "Eicher",
            "model": "188",
            "capacity_value": "18 HP",
            "capacity_class": "low"
        },
        {
            "id": "V034",
            "type_id": "T001",
            "make": "Eicher",
            "model": "242",
            "capacity_value": "25 HP, 960–1220 kg",
            "capacity_class": "low"
        },
        {
            "id": "V035",
            "type_id": "T001",
            "make": "Massey Ferguson",
            "model": "241 DI Maha Shakti",
            "capacity_value": "42 HP",
            "capacity_class": "medium"
        },
        {
            "id": "V036",
            "type_id": "T001",
            "make": "Eicher",
            "model": "485 Super Plus",
            "capacity_value": "49 HP, 1650 kg",
            "capacity_class": "medium"
        },
        {
            "id": "V037",
            "type_id": "T001",
            "make": "Eicher",
            "model": "557",
            "capacity_value": "50 HP",
            "capacity_class": "medium"
        },
        {
            "id": "V038",
            "type_id": "T001",
            "make": "Massey Ferguson",
            "model": "9500",
            "capacity_value": "58 HP",
            "capacity_class": "medium"
        },
        {
            "id": "V039",
            "type_id": "T002",
            "make": "Kartar",
            "model": "4000 Deluxe",
            "capacity_value": "100+ HP, 2.5 acres/hr, 2000 L grain tank",
            "capacity_class": "high"
        },
        {
            "id": "V040",
            "type_id": "T002",
            "make": "John Deere",
            "model": "W70 SynchroSmart",
            "capacity_value": "100 HP, multi-crop combine",
            "capacity_class": "high"
        },
        {
            "id": "V041",
            "type_id": "T002",
            "make": "Swaraj",
            "model": "8200",
            "capacity_value": "100+ HP, advanced multi-crop combine",
            "capacity_class": "high"
        },
        {
            "id": "V042",
            "type_id": "T003",
            "make": "Shaktiman",
            "model": "Regular Smart Rotavator",
            "capacity_value": "11–75 HP compatible",
            "capacity_class": "medium"
        },
        {
            "id": "V043",
            "type_id": "T003",
            "make": "Shaktiman",
            "model": "Hydraulic Side Shift VLS 175",
            "capacity_value": "side-shift heavy-duty tiller",
            "capacity_class": "medium"
        },
        {
            "id": "V044",
            "type_id": "T003",
            "make": "Fieldking",
            "model": "Rotavator Series",
            "capacity_value": "11–120 HP compatible",
            "capacity_class": "medium"
        },
        {
            "id": "V045",
            "type_id": "T004",
            "make": "Mahindra",
            "model": "Seed Drill",
            "capacity_value": "35–50 HP tractor seeder",
            "capacity_class": "medium"
        },
        {
            "id": "V046",
            "type_id": "T004",
            "make": "John Deere",
            "model": "Super Seeder",
            "capacity_value": "50+ HP tractor seeder/planter",
            "capacity_class": "high"
        },
        {
            "id": "V047",
            "type_id": "T004",
            "make": "Mahindra",
            "model": "Rice Transplanter LV63A",
            "capacity_value": "self-propelled 20 HP transplanter",
            "capacity_class": "medium"
        },
        {
            "id": "V048",
            "type_id": "T005",
            "make": "Fieldking",
            "model": "Disc Harrow",
            "capacity_value": "55–110 HP compatible",
            "capacity_class": "high"
        },
        {
            "id": "V049",
            "type_id": "T005",
            "make": "Mahindra",
            "model": "Disc Harrow",
            "capacity_value": "standard tractor-mounted",
            "capacity_class": "medium"
        },
        {
            "id": "V050",
            "type_id": "T006",
            "make": "Mahindra",
            "model": "CropMaster 400",
            "capacity_value": "400 L boom sprayer",
            "capacity_class": "medium"
        },
        {
            "id": "V051",
            "type_id": "T006",
            "make": "Shaktiman",
            "model": "Rakshak 400",
            "capacity_value": "400 L boom sprayer",
            "capacity_class": "medium"
        },
        {
            "id": "V052",
            "type_id": "T006",
            "make": "AV Agritech",
            "model": "600 L Boom Sprayer",
            "capacity_value": "400–600 L sprayer",
            "capacity_class": "medium"
        },
        {
            "id": "V053",
            "type_id": "T007",
            "make": "New Holland",
            "model": "BC5060",
            "capacity_value": "small square baler",
            "capacity_class": "medium"
        },
        {
            "id": "V054",
            "type_id": "T007",
            "make": "New Holland",
            "model": "Round Baler",
            "capacity_value": "tractor PTO baler",
            "capacity_class": "medium"
        },
        {
            "id": "V055",
            "type_id": "T008",
            "make": "JCB",
            "model": "NXT 205 Excavator",
            "capacity_value": "20 ton class excavator",
            "capacity_class": "high"
        },
        {
            "id": "V056",
            "type_id": "T009",
            "make": "JCB",
            "model": "3DX",
            "capacity_value": "49 HP, 7500+ kg",
            "capacity_class": "medium"
        },
        {
            "id": "V057",
            "type_id": "T009",
            "make": "JCB",
            "model": "3DX Super",
            "capacity_value": "74–92 HP, 8000+ kg",
            "capacity_class": "high"
        },
        {
            "id": "V058",
            "type_id": "T010",
            "make": "CAT",
            "model": "950 GC",
            "capacity_value": "2.5–4.4 m³ bucket",
            "capacity_class": "high"
        },
        {
            "id": "V059",
            "type_id": "T011",
            "make": "CAT",
            "model": "D6R Dozer",
            "capacity_value": "18 ton bulldozer",
            "capacity_class": "high"
        },
        {
            "id": "V060",
            "type_id": "T012",
            "make": "ACE",
            "model": "AG 176",
            "capacity_value": "motor grader 173 HP",
            "capacity_class": "high"
        },
        {
            "id": "V061",
            "type_id": "T012",
            "make": "Mahindra",
            "model": "RoadMaster G100",
            "capacity_value": "entry-level motor grader",
            "capacity_class": "medium"
        },
        {
            "id": "V062",
            "type_id": "T013",
            "make": "ACE",
            "model": "FX 210",
            "capacity_value": "20 ton crane",
            "capacity_class": "high"
        },
        {
            "id": "V063",
            "type_id": "T014",
            "make": "AJAX",
            "model": "ARGO 2000",
            "capacity_value": "2 m³ concrete mixer",
            "capacity_class": "medium"
        },
        {
            "id": "V064",
            "type_id": "T015",
            "make": "Volvo",
            "model": "SD110B",
            "capacity_value": "10–11 ton soil compactor",
            "capacity_class": "high"
        },
        {
            "id": "V065",
            "type_id": "T016",
            "make": "ACE",
            "model": "AF30D",
            "capacity_value": "3 ton forklift",
            "capacity_class": "medium"
        },
        {
            "id": "V066",
            "type_id": "T017",
            "make": "Marut",
            "model": "Agri Drone 10L",
            "capacity_value": "10 L payload",
            "capacity_class": "low"
        },
        {
            "id": "V067",
            "type_id": "T017",
            "make": "Garuda",
            "model": "Agri Drone Series",
            "capacity_value": "multi-crop spraying drone",
            "capacity_class": "low"
        }
    ],
    "operators": [
        {
            "id": "OPR001",
            "name": "Rajesh Builders",
            "phone": "+919876541001",
            "lat": 17.4065,
            "lng": 78.4772,
            "isOnline": true,
            "callCount": 0
        },
        {
            "id": "OPR002",
            "name": "Kisan Agri Services",
            "phone": "+919988771002",
            "lat": 17.42,
            "lng": 78.45,
            "isOnline": true,
            "callCount": 0
        },
        {
            "id": "OPR003",
            "name": "Hyderabad Cranes",
            "phone": "+919000001003",
            "lat": 17.385,
            "lng": 78.4867,
            "isOnline": false,
            "callCount": 0
        },
        {
            "id": "OPR004",
            "name": "Deccan Roadways",
            "phone": "+918888881004",
            "lat": 17.433,
            "lng": 78.46,
            "isOnline": true,
            "callCount": 0
        },
        {
            "id": "OPR005",
            "name": "Telangana Farms",
            "phone": "+917777771005",
            "lat": 17.5,
            "lng": 78.5,
            "isOnline": false,
            "callCount": 0
        },
        {
            "id": "OPR006",
            "name": "Test Tractor Operator",
            "phone": "+911234567890",
            "lat": 17.3850,
            "lng": 78.4867,
            "isOnline": true,
            "callCount": 0
        }
    ],
    "inventory": [
        {
            "id": "INV001",
            "operator_id": "OPR001",
            "variant_id": "V007",
            "machinery_type_id": "T001",
            "capacity_class": "high",
            "available_for_rent": true
        },
        {
            "id": "INV002",
            "operator_id": "OPR001",
            "variant_id": "V010",
            "machinery_type_id": "T001",
            "capacity_class": "high",
            "available_for_rent": true
        },
        {
            "id": "INV003",
            "operator_id": "OPR002",
            "variant_id": "V002",
            "machinery_type_id": "T001",
            "capacity_class": "low",
            "available_for_rent": true
        },
        {
            "id": "INV004",
            "operator_id": "OPR002",
            "variant_id": "V003",
            "machinery_type_id": "T001",
            "capacity_class": "medium",
            "available_for_rent": true
        },
        {
            "id": "INV005",
            "operator_id": "OPR003",
            "variant_id": "V013",
            "machinery_type_id": "T001",
            "capacity_class": "high",
            "available_for_rent": true
        },
        {
            "id": "INV006",
            "operator_id": "OPR003",
            "variant_id": "V009",
            "machinery_type_id": "T001",
            "capacity_class": "medium",
            "available_for_rent": true
        },
        {
            "id": "INV007",
            "operator_id": "OPR004",
            "variant_id": "V015",
            "machinery_type_id": "T001",
            "capacity_class": "medium",
            "available_for_rent": true
        },
        {
            "id": "INV008",
            "operator_id": "OPR004",
            "variant_id": "V012",
            "machinery_type_id": "T001",
            "capacity_class": "high",
            "available_for_rent": true
        },
        {
            "id": "INV009",
            "operator_id": "OPR005",
            "variant_id": "V001",
            "machinery_type_id": "T001",
            "capacity_class": "low",
            "available_for_rent": true
        },
        {
            "id": "INV010",
            "operator_id": "OPR005",
            "variant_id": "V017",
            "machinery_type_id": "T001",
            "capacity_class": "medium",
            "available_for_rent": true
        },
        {
            "id": "INV011",
            "operator_id": "OPR006",
            "variant_id": "V001",
            "machinery_type_id": "T001",
            "capacity_class": "low",
            "available_for_rent": true
        }
    ],
    "alerts": [
        {
            "id": "ALT001",
            "operator_id": "OPR001",
            "title": "Plowing Needed",
            "description": "Need 5 acres plowed urgently.",
            "lat": 17.41,
            "lng": 78.48,
            "expiry_date": "2025-12-10"
        },
        {
            "id": "ALT002",
            "operator_id": "OPR001",
            "title": "Harvesting Request",
            "description": "Wheat harvesting required.",
            "lat": 17.415,
            "lng": 78.475,
            "expiry_date": "2025-12-15"
        },
        {
            "id": "ALT003",
            "operator_id": "OPR002",
            "title": "Spraying Job",
            "description": "Pesticide spraying for cotton field.",
            "lat": 17.425,
            "lng": 78.455,
            "expiry_date": "2025-12-12"
        }
    ],
    "operator_alerts": [
        {
            "id": "OA001",
            "phone_number": "+919876541001",
            "machinery_type": "Tractor",
            "capacity_class": "low",
            "radius_km": 50.0,
            "duration_days": 5,
            "description": "Plowing 5 acres of land urgently.",
            "created_at": 1733750400000
        },
        {
            "id": "OA002",
            "phone_number": "+919876541001",
            "machinery_type": "Combine Harvester",
            "capacity_class": "medium",
            "radius_km": 20.0,
            "duration_days": 3,
            "description": "Wheat harvesting needed.",
            "created_at": 1733750400000
        },
        {
            "id": "OA003",
            "phone_number": "+919988771002",
            "machinery_type": "Sprayer",
            "capacity_class": "low",
            "radius_km": 10.0,
            "duration_days": 2,
            "description": "Cotton field spraying.",
            "created_at": 1733750400000
        }
    ],
    "customers": [
        {
            "id": "CUST001",
            "name": "Arjun Reddy",
            "email": "arjun.reddy@example.com",
            "phone": "+919876543210",
            "country": "India"
        },
        {
            "id": "CUST002",
            "name": "Priya Sharma",
            "email": "priya.sharma@example.com",
            "phone": "+919876543211",
            "country": "India"
        }
    ],
    "call_logs": [
        {
            "id": "CALL001",
            "customer_id": "CUST001",
            "operator_id": "OPR001",
            "operator_phone": "+919876541001",
            "timestamp": 1733750400000,
            "status": "ATTENDED",
            "machinery_type": "Tractor",
            "capacity_class": "medium"
        },
        {
            "id": "CALL002",
            "customer_id": "CUST002",
            "operator_id": "OPR002",
            "operator_phone": "+919988771002",
            "timestamp": 1733836800000,
            "status": "NOT_REACHABLE",
            "machinery_type": "Sprayer",
            "capacity_class": "low"
        }
    ]
}
"""
    }

    private suspend fun uploadCollection(collectionName: String, data: List<Any>) {
        if (data.isEmpty()) {
            Log.d(TAG, "Skipping empty collection: $collectionName")
            return
        }

        Log.d(TAG, "Seeding $collectionName (${data.size} items)...")
        
        var successCount = 0
        var failCount = 0

        data.forEach { item ->
            try {
                // Use reflection to get 'id' field if it exists, otherwise auto-generate
                val idField = item::class.java.getDeclaredField("id")
                idField.isAccessible = true
                val id = idField.get(item) as? String

                val docRef = if (!id.isNullOrEmpty()) {
                    db.collection(collectionName).document(id)
                } else {
                    db.collection(collectionName).document()
                }

                docRef.set(item).await()
                successCount++
            } catch (e: Exception) {
                Log.e(TAG, "Failed to upload item to $collectionName", e)
                failCount++
            }
        }
        
        Log.d(TAG, "Finished $collectionName: $successCount success, $failCount failed")
    }
}
