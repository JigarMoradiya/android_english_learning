package com.example.myapplication.data.generation.letter

import com.example.myapplication.main.age_group.from_3_to_5.coloring_alphabets.view_model.ColoringAlphabetModel

object LetterRepository {
    val all: List<LetterData> = listOf(
        LetterData("A", "Ant",        listOf("Apple", "Airplane", "Axe", "Alligator", "Arrow"),       phonicsSound = "Aaa Aaa Aaa",      highlightTimings = listOf(0.16, 0.64, 1.41, 1.93, 2.42, 3.37, 3.91, 4.11)),
        LetterData("B", "Bat",        listOf("Bee", "Ball", "Butterfly", "Boy", "Banana", "Balloon"), phonicsSound = "Buh Buh Buh",      highlightTimings = listOf(0.17, 0.59, 1.30, 1.64, 2.01, 3.13, 3.66, 3.92)),
        LetterData("C", "Cat",        listOf("Car", "Cake", "Candle", "Cow", "Carrot"),               phonicsSound = "Kuh Kuh Kuh",      highlightTimings = listOf(0.18, 0.64, 1.43, 1.87, 2.31, 3.23, 3.65, 3.86)),
        LetterData("D", "Drum",       listOf("Dog", "Duck", "Door", "Deer", "Doll"),                  phonicsSound = "Duh Duh Duh",      highlightTimings = listOf(0.17, 0.63, 1.30, 1.70, 2.11, 3.20, 3.66, 3.86)),
        LetterData("E", "Elephant",   listOf("Egg", "Eagle", "Ear", "Envelope", "Eye"),               phonicsSound = "Eh Eh Eh",         highlightTimings = listOf(0.32, 0.80, 1.63, 2.11, 2.55, 3.59, 4.12, 4.36)),
        LetterData("F", "Fish",       listOf("Fan", "Frog", "Fox", "Flower"),                         phonicsSound = "fff fff fff",      highlightTimings = listOf(0.30, 0.80, 1.52, 2.04, 2.65, 3.60, 4.23, 4.51)),
        LetterData("G", "Goat",       listOf("Grapes", "Giraffe", "Gift", "Girl", "Guitar"),          phonicsSound = "Guh Guh Guh",      highlightTimings = listOf(0.26, 0.79, 1.66, 2.06, 2.50, 3.22, 4.00, 4.26)),
        LetterData("H", "Hat",        listOf("Horse", "Hen", "House", "Hand", "Hammer"),              phonicsSound = "Huh Huh Huh",      highlightTimings = listOf(0.16, 0.73, 1.68, 2.07, 2.44, 3.49, 3.91, 4.12)),
        LetterData("I", "Icecream",   listOf("Igloo", "Island", "Ice"),                               phonicsSound = "Ih Ih Ih",         highlightTimings = listOf(0.15, 0.62, 1.49, 1.90, 2.30, 3.39, 4.21, 4.43)),
        LetterData("J", "Joker",      listOf("Jug", "Jellyfish", "Jam", "Jet", "Jar"),                phonicsSound = "Juh Juh Juh",      highlightTimings = listOf(0.16, 0.89, 1.72, 2.14, 2.56, 3.70, 4.19, 4.40)),
        LetterData("K", "Kiwi",       listOf("King", "Kite", "Key", "Knife", "Kangaroo"),             phonicsSound = "Kuh Kuh Kuh",      highlightTimings = listOf(0.18, 0.76, 1.63, 2.17, 2.71, 3.71, 4.23, 4.47)),
        LetterData("L", "Lion",       listOf("Lamp", "Leaf", "Leg", "Ladder", "Lock"),                phonicsSound = "Luh Luh Luh",      highlightTimings = listOf(0.13, 0.70, 1.54, 2.16, 2.81, 4.00, 4.72, 4.95)),
        LetterData("M", "Monkey",     listOf("Moon", "Mango", "Mushroom", "Mouse", "Mitten"),         phonicsSound = "Mmm Mmm Mmm",      highlightTimings = listOf(0.07, 0.54, 1.51, 2.01, 2.48, 3.72, 4.09, 4.36)),
        LetterData("N", "Nest",       listOf("Nose", "Nurse", "Net", "Neck"),                         phonicsSound = "nnn nnn nnn",      highlightTimings = listOf(0.07, 0.90, 1.75, 2.79, 3.80, 4.88, 5.38, 5.66)),
        LetterData("O", "Orange",     listOf("Owl", "Ox", "Octopus", "Onion", "Ostrich"),             phonicsSound = "Oh Oh Oh",         highlightTimings = listOf(0.16, 0.75, 1.46, 1.88, 2.27, 3.36, 3.89, 4.30)),
        LetterData("P", "Parrot",     listOf("Pig", "Pen", "Penguin", "Pot", "Pumpkin"),              phonicsSound = "Puh Puh Puh",      highlightTimings = listOf(0.16, 0.73, 1.49, 1.88, 2.30, 3.39, 3.87, 4.06)),
        LetterData("Q", "Queen",      listOf("Quill", "Quilt", "Question Mark", "Quiet"),             phonicsSound = "Kwuh Kwuh Kwuh",   highlightTimings = listOf(0.16, 0.63, 1.65, 2.10, 2.57, 3.77, 4.18, 4.33)),
        LetterData("R", "Rose",       listOf("Rabbit", "Road", "Rope", "Rocket"),                     phonicsSound = "Ruh Ruh Ruh",      highlightTimings = listOf(0.09, 0.60, 1.27, 1.71, 2.14, 3.22, 3.71, 3.95)),
        LetterData("S", "Sun",        listOf("Star", "Ship", "Snake", "Spoon", "Soap"),               phonicsSound = "Sss Sss Sss",      highlightTimings = listOf(0.16, 0.79, 1.82, 2.58, 3.39, 4.27, 4.82, 5.18)),
        LetterData("T", "Tiger",      listOf("Tree", "Train", "Table", "Teeth", "Tomato"),            phonicsSound = "Tuh Tuh Tuh",      highlightTimings = listOf(0.19, 0.73, 1.48, 1.81, 2.14, 2.98, 3.48, 3.83)),
        LetterData("U", "Umbrella",   listOf("Unicorn", "Uniform", "Utensil", "UFO"),                 phonicsSound = "Uh Uh Uh",         highlightTimings = listOf(0.26, 0.93, 1.82, 2.33, 2.75, 3.70, 4.47, 4.64)),
        LetterData("V", "Van",        listOf("Vase", "Volcano", "Violin", "Vegetable", "Vulture"),    phonicsSound = "Vuh Vuh Vuh",      highlightTimings = listOf(0.14, 0.77, 1.43, 2.00, 2.55, 3.42, 4.05, 4.37)),
        LetterData("W", "Watermelon", listOf("Wall", "Wolf", "Wheel", "Watch", "Window"),             phonicsSound = "Wuh Wuh Wuh",      highlightTimings = listOf(0.23, 0.93, 1.68, 2.35, 2.89, 3.85, 4.49, 4.70)),
        LetterData("X", "Xylophone",  listOf("X-ray", "Xmas-tree", "Xenops"),                         phonicsSound = "Ks Ks Ks",         highlightTimings = listOf(0.20, 0.65, 1.53, 2.00, 2.43, 3.71, 3.97, 4.18)),
        LetterData("Y", "Yoga",       listOf("Yak", "Yacht", "Yarn", "Yo-Yo"),                        phonicsSound = "Yuh Yuh Yuh",      highlightTimings = listOf(0.14, 0.76, 1.39, 1.96, 2.47, 3.68, 4.32, 4.52)),
        LetterData("Z", "Zebra",      listOf("Zoo", "Zero", "Zip", "Zigzag", "Zucchini"),             phonicsSound = "Zuh Zuh Zuh",      highlightTimings = listOf(0.10, 0.87, 1.68, 2.13, 2.55, 3.66, 4.26, 4.51)),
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