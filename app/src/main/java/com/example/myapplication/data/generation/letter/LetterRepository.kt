package com.example.myapplication.data.generation.letter

import com.example.myapplication.main.age_group.from_3_to_5.coloring_alphabets.view_model.ColoringAlphabetModel

object LetterRepository {
    val all: List<LetterData> = listOf(
        LetterData("A", "Ant",        listOf("Apple", "Airplane", "Axe", "Alligator", "Arrow"),       phonicsSound = "Aaa Aaa Aaa",      highlightTimings = listOf(0.08, 0.56, 1.27, 1.85, 2.34, 3.30, 3.84, 4.03)),
        LetterData("B", "Bat",        listOf("Bee", "Ball", "Butterfly", "Boy", "Banana", "Balloon"), phonicsSound = "Buh Buh Buh",      highlightTimings = listOf(0.09, 0.51, 1.07, 1.56, 1.93, 2.97, 3.59, 3.85)),
        LetterData("C", "Cat",        listOf("Car", "Cake", "Candle", "Cow", "Carrot"),               phonicsSound = "Kuh Kuh Kuh",      highlightTimings = listOf(0.07, 0.56, 1.27, 1.72, 2.02, 3.18, 3.67, 3.79)),
        LetterData("D", "Drum",       listOf("Dog", "Duck", "Door", "Deer", "Doll"),                  phonicsSound = "Duh Duh Duh",      highlightTimings = listOf(0.09, 0.55, 1.22, 1.62, 1.97, 3.12, 3.82, 3.94)),
        LetterData("E", "Elephant",   listOf("Egg", "Eagle", "Ear", "Envelope", "Eye"),               phonicsSound = "Eh Eh Eh",         highlightTimings = listOf(0.24, 0.72, 1.55, 2.03, 2.47, 3.52, 4.22, 4.57)),
        LetterData("F", "Fish",       listOf("Fan", "Frog", "Fox", "Flower"),                         phonicsSound = "Fuh Fuh Fuh",      highlightTimings = listOf(0.12, 0.59, 1.37, 1.77, 1.98, 3.42, 4.02, 4.44)),
        LetterData("G", "Goat",       listOf("Grapes", "Giraffe", "Gift", "Girl", "Guitar"),          phonicsSound = "Guh Guh Guh",      highlightTimings = listOf(0.12, 0.62, 1.42, 1.82, 2.22, 3.27, 3.93, 4.18)),
        LetterData("H", "Hat",        listOf("Horse", "Hen", "House", "Hand", "Hammer"),              phonicsSound = "Huh Huh Huh",      highlightTimings = listOf(0.08, 0.66, 1.42, 1.82, 2.22, 3.27, 3.97, 4.08)),
        LetterData("I", "Icecream",   listOf("Igloo", "Island", "Ice"),                               phonicsSound = "Ih Ih Ih",         highlightTimings = listOf(0.07, 0.54, 1.27, 1.72, 2.22, 3.32, 4.14, 4.52)),
        LetterData("J", "Joker",      listOf("Jug", "Jellyfish", "Jam", "Jet", "Jar"),                phonicsSound = "Juh Juh Juh",      highlightTimings = listOf(0.08, 0.67, 1.47, 1.87, 2.27, 3.37, 4.02, 4.32)),
        LetterData("K", "Kiwi",       listOf("King", "Kite", "Key", "Knife", "Kangaroo"),             phonicsSound = "Kuh Kuh Kuh",      highlightTimings = listOf(0.10, 0.68, 1.42, 1.87, 2.42, 3.37, 4.02, 4.27)),
        LetterData("L", "Lion",       listOf("Lamp", "Leaf", "Leg", "Ladder", "Lock"),                phonicsSound = "Luh Luh Luh",      highlightTimings = listOf(0.05, 0.62, 1.46, 1.92, 2.57, 3.77, 4.57, 4.69)),
        LetterData("M", "Monkey",     listOf("Moon", "Mango", "Mushroom", "Mouse", "Mitten"),         phonicsSound = "Mmm Mmm Mmm",      highlightTimings = listOf(0.05, 0.46, 1.43, 1.93, 2.40, 3.52, 4.01, 4.37)),
        LetterData("N", "Nest",       listOf("Nose", "Nurse", "Net", "Neck"),                         phonicsSound = "Nuh Nuh Nuh",      highlightTimings = listOf(0.12, 0.67, 1.48, 2.09, 2.66, 3.57, 4.06, 4.42)),
        LetterData("O", "Orange",     listOf("Owl", "Ox", "Octopus", "Onion", "Ostrich"),             phonicsSound = "Oh Oh Oh",         highlightTimings = listOf(0.08, 0.67, 1.32, 1.72, 2.19, 3.28, 3.81, 4.22)),
        LetterData("P", "Parrot",     listOf("Pig", "Pen", "Penguin", "Pot", "Pumpkin"),              phonicsSound = "Puh Puh Puh",      highlightTimings = listOf(0.07, 0.65, 1.32, 1.72, 2.12, 3.22, 3.79, 3.98)),
        LetterData("Q", "Queen",      listOf("Quill", "Quilt", "Question Mark", "Quiet"),             phonicsSound = "Kwuh Kwuh Kwuh",   highlightTimings = listOf(0.08, 0.55, 1.47, 1.92, 2.37, 3.42, 4.22, 4.57)),
        LetterData("R", "Rose",       listOf("Rabbit", "Road", "Rope", "Rocket"),                     phonicsSound = "Ruh Ruh Ruh",      highlightTimings = listOf(0.05, 0.52, 1.19, 1.52, 2.06, 3.14, 3.82, 4.22)),
        LetterData("S", "Sun",        listOf("Star", "Ship", "Snake", "Spoon", "Soap"),               phonicsSound = "Sss Sss Sss",      highlightTimings = listOf(0.08, 0.67, 1.57, 2.27, 2.82, 4.02, 4.62, 4.92)),
        LetterData("T", "Tiger",      listOf("Tree", "Train", "Table", "Teeth", "Tomato"),            phonicsSound = "Tuh Tuh Tuh",      highlightTimings = listOf(0.11, 0.65, 1.22, 1.62, 2.06, 2.90, 3.62, 3.97)),
        LetterData("U", "Umbrella",   listOf("Unicorn", "Uniform", "Utensil", "UFO"),                 phonicsSound = "Uh Uh Uh",         highlightTimings = listOf(0.18, 0.77, 1.62, 2.07, 2.52, 3.62, 4.39, 4.87)),
        LetterData("V", "Van",        listOf("Vase", "Volcano", "Violin", "Vegetable", "Vulture"),    phonicsSound = "Vuh Vuh Vuh",      highlightTimings = listOf(0.06, 0.69, 1.35, 1.92, 2.27, 3.34, 3.97, 4.30)),
        LetterData("W", "Watermelon", listOf("Wall", "Wolf", "Wheel", "Watch", "Window"),             phonicsSound = "Wuh Wuh Wuh",      highlightTimings = listOf(0.22, 0.77, 1.60, 2.12, 2.57, 3.76, 4.32, 4.90)),
        LetterData("X", "Xylophone",  listOf("X-ray", "Xmas-tree", "Xenops"),                         phonicsSound = "Ks Ks Ks",         highlightTimings = listOf(0.22, 0.87, 1.37, 1.82, 2.27, 3.52, 4.10, 4.62)),
        LetterData("Y", "Yoga",       listOf("Yak", "Yacht", "Yarn", "Yo-Yo"),                        phonicsSound = "Yuh Yuh Yuh",      highlightTimings = listOf(0.06, 0.68, 1.31, 1.88, 2.32, 3.60, 4.24, 4.67)),
        LetterData("Z", "Zebra",      listOf("Zoo", "Zero", "Zip", "Zigzag", "Zucchini"),             phonicsSound = "Zuh Zuh Zuh",      highlightTimings = listOf(0.12, 0.72, 1.60, 2.05, 2.47, 3.58, 4.45, 4.71)),
    )

    val missingLetterEasyWords4Basic = listOf(
        "Book","Ball","Cake","Doll","Fish","Frog","Girl","Home","Hand",
        "King","Neck","Kite","Leaf","Lock","Moon","Nest","Rose","Star",
        "Tree","Wall","Zero"
    )

    val missingLetterEasyWords = listOf(
        "Ant","Axe","Bee","Boy","Bus","Bat","Cow","Car","Cat","Dog",
        "Egg","Ear","Eye","Fan","Fox","Hen","Ice","Jet","Jug","Jar",
        "Jam","Key","Map","Pen","Pot","Leg","Net","Pig","Pen","Sun",
        "UFO","Van","Yak","Zoo","Zip"
    )

    val missingLetterMediumWords = listOf(
        "Boat","Goat","Gift","Lamp","Rope","Road","Ship","Vase","Wolf","Yarn",
        "Apple","Arrow","Eagle","Igloo","Horse","House","Knife","Mango","Mouse",
        "Nurse","Onion","Queen","Quill","Quilt","Snake","Spoon","Tiger","Train",
        "Table","Teeth","Wheel","Watch","Yacht","Zebra",
        "Office","Garden","School","Teacher","Banana","Balloon","Candle",
        "Guitar","Hammer","Rabbit","Window"
    )

    val missingLetterHardWords = listOf(
        "Soap","Mitten","Elephant","Dinosaur","Computer","Banana","Jupiter","Astonaut"
    )

    val vocabularyCategoryAnimals = listOf("Dog","Cat","Cow","Tiger","Monkey","Elephant","Horse","Sheep","Lion","Kangaroo","Camel","Goat","Giraffe","Donkey","Cheetah","Mouse","Rabbit","Zebra","Frog","Leopard","Turtle","Squirrel","Hippopotamus","Deer","Ox","Bear","Wolf","Fox","Pig","Alligator","Snake","Antelope","Gorilla","Rhinoceros","Koala","Panda","Hyena","Hedgehog","Raccoon","Yak")

    val vocabularyCategoryBirds = listOf("Sparrow","Parrot","Peacock","Crow","Eagle","Pigeon","Owl","Duck","Swan","Hen","Rooster","Turkey","Penguin","Woodpecker","Flamingo","Seagull","Kingfisher","Canary","Dove","Vulture","Ostrich")

    val vocabularyCategoryFruits = listOf("Banana","Apple","Orange","Mango","Kiwi","Grapes","Pineapple","Papaya","Strawberry","Blueberry","Raspberry","Watermelon","Muskmelon","Guava","Pomegranate","Peach","Pear","Plum","Lychee","Coconut","Cherry","Apricot","Fig","Dragonfruit")

    val vocabularyCategoryVegetables = listOf("Carrot","Potato","Tomato","Onion","Garlic","Cabbage","Brinjal","Capsicum","Ladyfinger","Cauliflower","Broccoli","Spinach","Lettuce","Peas","Cucumber","Pumpkin","Radish","Beetroot","Corn","Chili","Turnip","Celery","Zucchini")

    val vocabularyCategoryColor = listOf("Red","Blue","Yellow","Green","Sky Blue","Purple","Orange","Pink","Brown","Gray","Black","White","Navy","Crimson","Scarlet","Turquoise","Violet","Beige")

    val vocabularyCategoryShape = listOf("Circle","Square","Triangle","Rectangle","Star","Oval","Heart","Arrow","Cross","Trapezoid","Parallelogram","Crescent","Cube","Sphere","Cone","Cylinder","Diamond","Pentagon","Hexagon","Octagon")

    val vocabularyCategoryVehicle = listOf("Car","Bus","Bike","Train","Airplane","Truck","Van","Bicycle","Scooter","Ship","Boat","Helicopter","Jeep","Tractor","Ambulance","Firetruck","Police Car","Submarine","Rocket","Taxi","Forklift","Dump Truck","JCB")

    val vocabularyCategoryAllForListenAndSelect: List<String> = vocabularyCategoryAnimals + vocabularyCategoryBirds + vocabularyCategoryFruits + vocabularyCategoryVegetables + vocabularyCategoryColor + vocabularyCategoryShape + vocabularyCategoryVehicle
    val vocabularyCategoryAllForWordMatchImage: List<String> = vocabularyCategoryAnimals + vocabularyCategoryBirds + vocabularyCategoryFruits + vocabularyCategoryVegetables + vocabularyCategoryShape + vocabularyCategoryVehicle

    val colorAlphabets: List<ColoringAlphabetModel>
        get() = all.map { data ->

            // SAME AS iOS
            val chosenWord = listOf(data.mainWord).randomOrNull() ?: data.mainWord
            // if you want altWords also:
            // val chosenWord = (listOf(data.mainWord) + data.altWords).random()

            ColoringAlphabetModel(
                letter = data.letter,
                word = chosenWord,
                outlineImageName = "${data.letter.lowercase()}_outline_c",
//                outlineImageName = "a_outline_circle",
                audioName = null
            )
        }
}