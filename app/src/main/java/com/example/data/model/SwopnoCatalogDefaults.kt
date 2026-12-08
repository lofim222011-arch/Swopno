package com.example.data.model

object SwopnoCatalogDefaults {

    val categories: List<EventCategory> = listOf(
        EventCategory(
            id = "cat_wedding",
            name = "বিয়ে ও বিবাহ",
            description = "রাজকীয় বিবাহ মঞ্চ, ফুলের কারুকাজ, অভ্যর্থনা, কেটারিং এবং সম্পূর্ণ বিবাহ ব্যবস্থাপনা।",
            startingPrice = 150000L,
            imageKey = "img_hero_wedding",
            displayOrder = 1,
            popular = true,
            active = true
        ),
        EventCategory(
            id = "cat_holud",
            name = "গায়ে হলুদ",
            description = "গাঁদা ও রজনীগন্ধা ফুলে সাজানো প্রাণবন্ত গায়ে হলুদের স্টেজ, ডালা-কুলা ও লোকজ সাজসজ্জা।",
            startingPrice = 65000L,
            imageKey = "img_cat_holud",
            displayOrder = 2,
            popular = true,
            active = true
        ),
        EventCategory(
            id = "cat_birthday",
            name = "জন্মদিন",
            description = "থিমভিত্তিক বেলুন ও ফ্লোরাল ডেকোরেশন, কাস্টম কেক কর্নার, ফটোবুথ এবং ম্যাজিক শো।",
            startingPrice = 25000L,
            imageKey = "img_cat_celebration",
            displayOrder = 3,
            popular = true,
            active = true
        ),
        EventCategory(
            id = "cat_engagement",
            name = "এনগেজমেন্ট",
            description = "আংটি বদল অনুষ্ঠানের জন্য মার্জিত লাক্সারি ফ্লোরাল আর্চ, ক্যান্ডেল লাইট ও ডাইনিং সেটআপ।",
            startingPrice = 75000L,
            imageKey = "img_cat_celebration",
            displayOrder = 4,
            popular = true,
            active = true
        ),
        EventCategory(
            id = "cat_annaprashan",
            name = "অন্নপ্রাশন",
            description = "শিশুর প্রথম অন্নপ্রাশন বা মুখেভাত অনুষ্ঠানের ঐতিহ্যবাহী পুষ্পসজ্জা ও পারিবারিক ভোজ।",
            startingPrice = 35000L,
            imageKey = "img_cat_holud",
            displayOrder = 5,
            popular = false,
            active = true
        ),
        EventCategory(
            id = "cat_puja",
            name = "পূজা ও ধর্মীয় অনুষ্ঠান",
            description = "দুর্গাপূজা, সরস্বতী পূজা, মিলাদ মাহফিল ও ধর্মীয় আয়োজনের সুশৃঙ্খল মণ্ডপ ও আলোকসজ্জা।",
            startingPrice = 45000L,
            imageKey = "img_cat_holud",
            displayOrder = 6,
            popular = false,
            active = true
        ),
        EventCategory(
            id = "cat_corporate",
            name = "কর্পোরেট অনুষ্ঠান",
            description = "বার্ষিক সাধারণ সভা, প্রোডাক্ট লঞ্চ, কনফারেন্স, অ্যাওয়ার্ড নাইট এবং গালা ডিনার।",
            startingPrice = 95000L,
            imageKey = "img_cat_corporate",
            displayOrder = 7,
            popular = true,
            active = true
        ),
        EventCategory(
            id = "cat_school_college",
            name = "স্কুল ও কলেজ অনুষ্ঠান",
            description = "নবীনবরণ, বিদায় সংবর্ধনা, পুনর্মিলনী, বার্ষিক ক্রীড়া ও পুরস্কার বিতরণী অনুষ্ঠান।",
            startingPrice = 55000L,
            imageKey = "img_cat_corporate",
            displayOrder = 8,
            popular = false,
            active = true
        ),
        EventCategory(
            id = "cat_cultural",
            name = "সাংস্কৃতিক অনুষ্ঠান",
            description = "কনসার্ট, নাট্যোৎসব, পহেলা বৈশাখ, নবান্ন উৎসব ও মঞ্চ পরিবেশনার সাউন্ড ও লাইটিং।",
            startingPrice = 85000L,
            imageKey = "img_hero_wedding",
            displayOrder = 9,
            popular = false,
            active = true
        ),
        EventCategory(
            id = "cat_other",
            name = "অন্যান্য অনুষ্ঠান",
            description = "বিবাহবার্ষিকী, গৃহপ্রবেশ, বেবি শাওয়ার ও যেকোনো ব্যক্তিগত বিশেষ দিনের কাস্টম আয়োজন।",
            startingPrice = 30000L,
            imageKey = "img_cat_celebration",
            displayOrder = 10,
            popular = false,
            active = true
        )
    )

    val packages: List<EventPackage> = listOf(
        EventPackage(
            id = "pkg_wedding_royal",
            categoryId = "cat_wedding",
            categoryName = "বিয়ে ও বিবাহ",
            name = "রয়্যাল এমেরাল্ড ওয়েডিং",
            description = "তাজা ফুলের রাজকীয় মঞ্চ, প্রবেশ তোরণ, ভিআইপি আসন, ৩৫০ জনের প্রিমিয়াম কাচ্চি ও ডিনার, সিনেমাটিক ফটোগ্রাফি।",
            price = 285000L,
            guestCapacity = "৩৫০ - ৫০০ জন",
            features = listOf(
                "লাক্সারি এমেরাল্ড ও গোল্ড মঞ্চ ডেকোরেশন",
                "প্রবেশপথ ফ্লোরাল টানেল ও লাইটিং",
                "সিনেমাটোগ্রাফি + ড্রোন + ৪০০ প্রিন্ট",
                "সাহেবি কাচ্চি ও কাবাব কেটারিং সমন্বয়",
                "ডেডিকেটেড ইভেন্ট ডিরেক্টর ও হোস্ট টিম"
            ),
            imageKey = "img_hero_wedding",
            badgeText = "জনপ্রিয়",
            featured = true,
            active = true
        ),
        EventPackage(
            id = "pkg_wedding_classic",
            categoryId = "cat_wedding",
            categoryName = "বিয়ে ও বিবাহ",
            name = "ক্লাসিক শ্যাম্পেইন ওয়েডিং",
            description = "মার্জিত বিবাহ মঞ্চ, আলোকসজ্জা, সাউন্ড সিস্টেম এবং অতিথি অভ্যর্থনার সম্পূর্ণ প্যাকেজ।",
            price = 150000L,
            guestCapacity = "২০০ - ৩০০ জন",
            features = listOf(
                "শ্যাম্পেইন গোল্ড স্টেজ ও পালকি এন্ট্রি",
                "হলরুম অ্যাম্বিয়েন্ট লাইটিং",
                "ডুয়াল ক্যামেরা ফটোগ্রাফি ও ভিডিও",
                "অতিথি আসন ও টেবিল ফ্লোরাল সেটআপ"
            ),
            imageKey = "img_hero_wedding",
            badgeText = "বেস্ট ভ্যালু",
            featured = false,
            active = true
        ),
        EventPackage(
            id = "pkg_holud_utshob",
            categoryId = "cat_holud",
            categoryName = "গায়ে হলুদ",
            name = "সোনালী গাঁদা হলুদ উৎসব",
            description = "ঐতিহ্যবাহী গাঁদা ফুল, কাঁসা-পিতলের ডালা, ফটো বুথ, ডিজে সাউন্ড ও আল্পনা সাজসজ্জা।",
            price = 65000L,
            guestCapacity = "১৫০ - ২৫০ জন",
            features = listOf(
                "তাজা গাঁদা ও কাঁচা ফুলের স্টেজ",
                "২৪টি সাজানো হলুদের ডালা ও কুলা",
                "ফেয়ারি লাইট ও রঙিন ছাতা ডেকোর",
                "সাউন্ড সিস্টেম ও হলুদ ফটোগ্রাফি"
            ),
            imageKey = "img_cat_holud",
            badgeText = "বেস্টসেলার",
            featured = true,
            active = true
        ),
        EventPackage(
            id = "pkg_birthday_dream",
            categoryId = "cat_birthday",
            categoryName = "জন্মদিন",
            name = "ড্রিমল্যান্ড জন্মদিন প্যাকেজ",
            description = "কাস্টম থিম ব্যাকড্রপ, অর্গানিক বেলুন আর্চ, ডেজার্ট টেবিল, ফটোগ্রাফি ও সঞ্চালনা।",
            price = 25000L,
            guestCapacity = "৫০ - ১২০ জন",
            features = listOf(
                "থিমভিত্তিক থ্রিডি ব্যাকড্রপ ও নাম সাইন",
                "অর্গানিক গোল্ড-ইভরি বেলুন গারল্যান্ড",
                "ম্যাজিশিয়ান ও কিডস অ্যাক্টিভিটি জোন",
                "ইভেন্ট ফটোগ্রাফি ও অ্যালবাম"
            ),
            imageKey = "img_cat_celebration",
            badgeText = "সাশ্রয়ী",
            featured = true,
            active = true
        ),
        EventPackage(
            id = "pkg_engagement_aura",
            categoryId = "cat_engagement",
            categoryName = "এনগেজমেন্ট",
            name = "শ্যাম্পেইন আংটি বদল গালা",
            description = "মিনামালিস্টিক লাক্সারি ফ্লোরাল আর্চ, ক্যান্ডেল ও ক্রিস্টাল সেন্টারপিস সহ আধুনিক এনগেজমেন্ট আয়োজন।",
            price = 75000L,
            guestCapacity = "১০০ - ২০০ জন",
            features = listOf(
                "ইভরি ও গোল্ড ফ্লোরাল রিং স্টেজ",
                "রিং-বক্স কাস্টম পডিয়াম ও ক্যান্ডেল",
                "কাপল প্রি-ইভেন্ট পোর্ট্রেট সেশন",
                "সাউন্ড ও সফট অ্যাকোস্টিক সেটআপ"
            ),
            imageKey = "img_cat_celebration",
            badgeText = "প্রিমিয়াম",
            featured = true,
            active = true
        ),
        EventPackage(
            id = "pkg_annaprashan_blessing",
            categoryId = "cat_annaprashan",
            categoryName = "অন্নপ্রাশন",
            name = "শুভ অন্নপ্রাশন পারিবারিক প্যাকেজ",
            description = "শিশুর মুখেভাত অনুষ্ঠানের জন্য ঐতিহ্যবাহী শাপলা-পদ্ম থিম মঞ্চ, পুষ্পসজ্জা ও পারিবারিক ডাইনিং।",
            price = 35000L,
            guestCapacity = "৮০ - ১৫০ জন",
            features = listOf(
                "ঐতিহ্যবাহী কলাগাছ ও পদ্ম মোটিফ স্টেজ",
                "শিশুর আসন ও পিতলের থালা সাজানো",
                "ফ্যামিলি পোর্ট্রেট ও ক্যান্ডিড ফটোগ্রাফি",
                "হল লাইটিং ও অতিথি আপ্যায়ন"
            ),
            imageKey = "img_cat_holud",
            featured = false,
            active = true
        ),
        EventPackage(
            id = "pkg_puja_mandap",
            categoryId = "cat_puja",
            categoryName = "পূজা ও ধর্মীয় অনুষ্ঠান",
            name = "পবিত্র মণ্ডপ ও ভক্তি আয়োজন",
            description = "সুশৃঙ্খল মণ্ডপ নির্মাণ, আলোকসজ্জা, সাউন্ড, প্রসাদ ও অতিথি সেবার পূর্ণাঙ্গ ব্যবস্থাপনা।",
            price = 45000L,
            guestCapacity = "১৫০ - ৪০০ জন",
            features = listOf(
                "থিমভিত্তিক পূজা মণ্ডপ ও ফুলের মালা",
                "প্রফেশনাল লাইন-অ্যারে সাউন্ড সিস্টেম",
                "প্রসাদ বিতরণ কর্নার ও স্বেচ্ছাসেবক",
                "এলইডি ফ্লাড ও ফেস্টিভ আলোকসজ্জা"
            ),
            imageKey = "img_cat_holud",
            featured = false,
            active = true
        ),
        EventPackage(
            id = "pkg_corporate_summit",
            categoryId = "cat_corporate",
            categoryName = "কর্পোরেট অনুষ্ঠান",
            name = "এক্সিকিউটিভ কর্পোরেট সামিট",
            description = "এলইডি ওয়াল, ব্র্যান্ডেড স্টেজ, কনফারেন্স সাউন্ড, রেজিস্ট্রেশন ডেস্ক ও কর্পোরেট লাঞ্চ।",
            price = 125000L,
            guestCapacity = "১৫০ - ৩৫০ জন",
            features = listOf(
                "১৬x৯ ফুট হাই-রেজোলিউশন এলইডি ওয়াল",
                "কর্পোরেট ব্র্যান্ডেড ব্যাকড্রপ ও পডিয়াম",
                "ডিজিটাল রেজিস্ট্রেশন ও ব্যাজিং ডেস্ক",
                "বাফে লাঞ্চ ও কফি ব্রেক সমন্বয়"
            ),
            imageKey = "img_cat_corporate",
            badgeText = "কর্পোরেট চয়েস",
            featured = true,
            active = true
        ),
        EventPackage(
            id = "pkg_campus_fest",
            categoryId = "cat_school_college",
            categoryName = "স্কুল ও কলেজ অনুষ্ঠান",
            name = "ক্যাম্পাস গ্র্যান্ড ফেস্ট",
            description = "নবীনবরণ, পুনর্মিলনী ও বার্ষিক অনুষ্ঠানের জন্য বড় মঞ্চ, সাউন্ড, ফটোগ্রাফি ও অতিথি গ্যালারি।",
            price = 55000L,
            guestCapacity = "৩০০ - ৮০০ জন",
            features = listOf(
                "প্রশস্ত অডিটোরিয়াম বা মাঠ মঞ্চ",
                "হাই-পাওয়ার লাইন অ্যারে সাউন্ড",
                "ক্রেস্ট, সার্টিফিকেট ও গিফট হ্যাম্পার ডেস্ক",
                "ইভেন্ট ভিডিও ও লাইভ প্রজেকশন"
            ),
            imageKey = "img_cat_corporate",
            featured = false,
            active = true
        ),
        EventPackage(
            id = "pkg_cultural_niche",
            categoryId = "cat_cultural",
            categoryName = "সাংস্কৃতিক অনুষ্ঠান",
            name = "স্বপ্ন সাংস্কৃতিক সন্ধ্যা",
            description = "কনসার্ট ও সাংস্কৃতিক উৎসবের জন্য কনসার্ট-গ্রেড সাউন্ড, মুভিং হেড লাইটিং ও ব্যাকস্টেজ।",
            price = 85000L,
            guestCapacity = "২৫০ - ৬০০ জন",
            features = listOf(
                "কনসার্ট গ্রেড সাউন্ড ও মনিটর সিস্টেম",
                "ডিএমএক্স মুভিং হেড ও ফগ ইফেক্ট",
                "পারফরমার গ্রিনরুম ও স্টেজ ম্যানেজমেন্ট",
                "মাল্টি-ক্যাম ভিডিও রেকর্ডিং"
            ),
            imageKey = "img_hero_wedding",
            featured = false,
            active = true
        ),
        EventPackage(
            id = "pkg_other_custom",
            categoryId = "cat_other",
            categoryName = "অন্যান্য অনুষ্ঠান",
            name = "কাস্টম সেলিব্রেশন প্যাকেজ",
            description = "বিবাহবার্ষিকী, বেবি শাওয়ার বা গৃহপ্রবেশের জন্য আপনার পছন্দমতো সাজসজ্জা ও আপ্যায়ন।",
            price = 30000L,
            guestCapacity = "৪০ - ১০০ জন",
            features = listOf(
                "কাস্টম কালার থিম ফ্লোরাল ডেকোর",
                "ফটো কর্নার ও ওয়েলকাম বোর্ড",
                "হোম বা রুফটপ লাইটিং",
                "ফটোগ্রাফি ও কেটারিং সাপোর্ট"
            ),
            imageKey = "img_cat_celebration",
            featured = false,
            active = true
        )
    )

    val events: List<EventItem> = listOf(
        EventItem(
            id = "evt_dhaka_bridal",
            title = "স্বপ্ন ব্রাইডাল ও ওয়েডিং শোকেস ২০২৬",
            categoryId = "cat_wedding",
            categoryName = "বিয়ে ও বিবাহ",
            eventDate = "১২ ডিসেম্বর, ২০২৬",
            venue = "ইন্টারন্যাশনাল কনভেনশন সিটি বসুন্ধরা, ঢাকা",
            description = "নতুন মৌসুমের এমেরাল্ড ও শ্যাম্পেইন গোল্ড বিবাহ মঞ্চের সরাসরি প্রদর্শনী ও লাইভ কনসালটেশন।",
            imageKey = "img_hero_wedding",
            startingPrice = 150000L,
            upcoming = true,
            active = true
        ),
        EventItem(
            id = "evt_holud_carnival",
            title = "হেমন্ত গায়ে হলুদ কার্নিভাল",
            categoryId = "cat_holud",
            categoryName = "গায়ে হলুদ",
            eventDate = "১৮ ডিসেম্বর, ২০২৬",
            venue = "গুলশান গার্ডেন লাউঞ্জ, ঢাকা",
            description = "দেশীয় গাঁদা ফুল ও আল্পনা শিল্পের সমন্বয়ে ঐতিহ্যবাহী গায়ে হলুদের বিশেষ আয়োজন।",
            imageKey = "img_cat_holud",
            startingPrice = 65000L,
            upcoming = true,
            active = true
        ),
        EventItem(
            id = "evt_corp_gala",
            title = "বাংলাদেশ টেক লিডার্স গালা নাইট",
            categoryId = "cat_corporate",
            categoryName = "কর্পোরেট অনুষ্ঠান",
            eventDate = "২৪ ডিসেম্বর, ২০২৬",
            venue = "হোটেল ইন্টারকন্টিনেন্টাল, ঢাকা",
            description = "৩০০ জন কর্পোরেট অতিথির জন্য আধুনিক এলইডি স্টেজ ও গালা ডিনার ব্যবস্থাপনা।",
            imageKey = "img_cat_corporate",
            startingPrice = 125000L,
            upcoming = true,
            active = true
        ),
        EventItem(
            id = "evt_gallery_eng",
            title = "শ্যাম্পেইন ব্লুম এনগেজমেন্ট নাইট",
            categoryId = "cat_engagement",
            categoryName = "এনগেজমেন্ট",
            eventDate = "সম্পন্ন গ্যালারি",
            venue = "বনানী লেকভিউ হল, ঢাকা",
            description = "স্বপ্ন ইভেন্টের তত্ত্বাবধানে সফলভাবে সম্পন্ন হওয়া একটি স্বপ্নিল এনগেজমেন্ট আয়োজন।",
            imageKey = "img_cat_celebration",
            startingPrice = 75000L,
            upcoming = false,
            active = true
        )
    )

    val offers: List<SpecialOffer> = listOf(
        SpecialOffer(
            id = "off_winter_wedding",
            title = "শীতকালীন বিবাহ উৎসবে ১৫% বিশেষ ছাড়!",
            description = "রয়্যাল এমেরাল্ড বা ক্লাসিক ওয়েডিং প্যাকেজে প্রোমো কোড ব্যবহার করলে পাচ্ছেন সরাসরি ১৫% ছাড়।",
            discountPercent = 15,
            promoCode = "SWOPNO15",
            validUntil = "৩১ ডিসেম্বর, ২০২৬ পর্যন্ত",
            categoryId = "cat_wedding",
            imageKey = "img_hero_wedding",
            active = true
        ),
        SpecialOffer(
            id = "off_holud_combo",
            title = "বিয়ে ও গায়ে হলুদ কম্বোতে ১০% ছাড়",
            description = "একসাথে দুটি অনুষ্ঠান বুকিং করলে ফটোগ্রাফি ও স্টেজ ডেকোরে ১০% বিশেষ সাশ্রয়।",
            discountPercent = 10,
            promoCode = "HOLUD10",
            validUntil = "১৫ জানুয়ারি, ২০২৭ পর্যন্ত",
            categoryId = "cat_holud",
            imageKey = "img_cat_holud",
            active = true
        ),
        SpecialOffer(
            id = "off_corporate_early",
            title = "কর্পোরেট ও ক্যাম্পাস আর্লি বার্ড ১২% ছাড়",
            description = "অন্তত ২১ দিন আগে কর্পোরেট বা স্কুল-কলেজ অনুষ্ঠান বুকিংয়ে ১২% ডিসকাউন্ট।",
            discountPercent = 12,
            promoCode = "CORP12",
            validUntil = "২৮ ফেব্রুয়ারি, ২০২৭ পর্যন্ত",
            categoryId = "cat_corporate",
            imageKey = "img_cat_corporate",
            active = true
        )
    )

    val decorationOptions = listOf(
        "এমেরাল্ড ও শ্যাম্পেইন গোল্ড লাক্সারি থিম",
        "তাজা ফুলের রাজকীয় মঞ্চ (গোলাপ ও রজনীগন্ধা)",
        "ঐতিহ্যবাহী গাঁদা ও আল্পনা থিম",
        "মিনিমালিস্টিক প্যাস্টেল ও ক্যান্ডেল থিম",
        "কর্পোরেট এলইডি ও আধুনিক ব্র্যান্ডেড থিম"
    )

    val cateringOptions = listOf(
        "সাহেবি কাচ্চি ও কাবাব প্রিমিয়াম বাফে",
        "ঐতিহ্যবাহী বাংলা ভোজ মেনু",
        "কন্টিনেন্টাল ও থাই-চাইনিজ ফিউশন",
        "স্ন্যাকস, কফি ও ডেজার্ট বার",
        "কেটারিং প্রয়োজন নেই (শুধুমাত্র ডেকোর ও আয়োজন)"
    )

    val photographyOptions = listOf(
        "সিনেমাটোগ্রাফি + ড্রোন + ক্যান্ডিড ফটোগ্রাফি",
        "ডুয়াল ডিএসএলআর ফটোগ্রাফি ও এইচডি ভিডিও",
        "স্ট্যান্ডার্ড ইভেন্ট ফটোগ্রাফি",
        "ফটোগ্রাফি প্রয়োজন নেই"
    )

    val lightingSoundOptions = listOf(
        "কনসার্ট-গ্রেড সাউন্ড ও ডিএমএক্স অ্যাম্বিয়েন্ট লাইটিং",
        "ওয়ার্ম ফেয়ারি লাইট ও একোস্টিক সাউন্ড সিস্টেম",
        "বেসিক হল সাউন্ড ও স্পটলাইট",
        "আলাদা সাউন্ড ও লাইটিং প্রয়োজন নেই"
    )

    val banners: List<PromoBanner> = listOf(
        PromoBanner(
            id = "bnr_royal_wedding",
            title = "রাজকীয় এমেরাল্ড ও গোল্ড বিবাহ",
            subtitle = "নতুন মৌসুমের প্রিমিয়াম বিবাহ মঞ্চ ও ফুলের সজ্জায় ১৫% পর্যন্ত বিশেষ ছাড়!",
            badgeText = "সিগনেচার কালেকশন",
            imageKey = "img_hero_wedding",
            categoryId = "cat_wedding",
            promoCode = "SWOPNO15",
            displayOrder = 1,
            active = true
        ),
        PromoBanner(
            id = "bnr_holud_festival",
            title = "স্বপ্নময় গাঁদা ও আল্পনা গায়ে হলুদ",
            subtitle = "সাজানো ডালা, লাইভ ঢোল ও প্রাণবন্ত স্টেজ ডেকোরেশন মাত্র ৳৬৫,০০০ থেকে।",
            badgeText = "বেস্টসেলার",
            imageKey = "img_cat_holud",
            categoryId = "cat_holud",
            promoCode = "HOLUD10",
            displayOrder = 2,
            active = true
        ),
        PromoBanner(
            id = "bnr_corporate_gala",
            title = "এক্সিকিউটিভ কর্পোরেট গালা ও সামিট",
            subtitle = "এলইডি ওয়াল, লাইন অ্যারে সাউন্ড ও পূর্ণাঙ্গ ব্র্যান্ড প্রোডাকশন।",
            badgeText = "কর্পোরেট প্রো",
            imageKey = "img_cat_corporate",
            categoryId = "cat_corporate",
            promoCode = "CORP12",
            displayOrder = 3,
            active = true
        )
    )

    val popularServices: List<PopularService> = listOf(
        PopularService(
            id = "srv_decor",
            title = "মঞ্চ ডেকোরেশন",
            subtitle = "তাজা ফুল ও লাক্সারি থিম",
            serviceTag = "এমেরাল্ড ও শ্যাম্পেইন গোল্ড লাক্সারি থিম",
            imageKey = "img_hero_wedding"
        ),
        PopularService(
            id = "srv_catering",
            title = "সাহেবি কেটারিং",
            subtitle = "কাচ্চি, কাবাব ও ফিউশন ভোজ",
            serviceTag = "সাহেবি কাচ্চি ও কাবাব প্রিমিয়াম বাফে",
            imageKey = "img_cat_holud"
        ),
        PopularService(
            id = "srv_photo",
            title = "সিনেমাটোগ্রাফি",
            subtitle = "ড্রোন ও ক্যান্ডিড শুট",
            serviceTag = "সিনেমাটোগ্রাফি + ড্রোন + ক্যান্ডিড ফটোগ্রাফি",
            imageKey = "img_cat_celebration"
        ),
        PopularService(
            id = "srv_sound",
            title = "লাইটিং ও সাউন্ড",
            subtitle = "ডিএমএক্স ও কনসার্ট গ্রেড",
            serviceTag = "কনসার্ট-গ্রেড সাউন্ড ও ডিএমএক্স অ্যাম্বিয়েন্ট লাইটিং",
            imageKey = "img_cat_corporate"
        )
    )
}
