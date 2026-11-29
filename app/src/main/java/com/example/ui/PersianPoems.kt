package com.example.ui

data class PersianPoem(
    val firstLine: String,
    val secondLine: String,
    val poet: String
) {
    val fullText: String
        get() = "$firstLine\n$secondLine"
}

val persianPoems = listOf(
    PersianPoem(
        firstLine = "درخت دوستی بنشان که کام دل به بار آرد",
        secondLine = "نهال دشمنی برکن که رنج بی‌شمار آرد",
        poet = "حافظ"
    ),
    PersianPoem(
        firstLine = "آسایش دو گیتی تفسیر این دو حرف است",
        secondLine = "با دوستان مروت با دشمنان مدارا",
        poet = "حافظ"
    ),
    PersianPoem(
        firstLine = "رواق منظر چشم من آشیانه توست",
        secondLine = "کرم نما و فرود آ که خانه خانه توست",
        poet = "حافظ"
    ),
    PersianPoem(
        firstLine = "رسید مژده که ایام غم نخواهد ماند",
        secondLine = "چنان نماند چنین نیز هم نخواهد ماند",
        poet = "حافظ"
    ),
    PersianPoem(
        firstLine = "ما نگوییم بد و میل به ناحق نکنیم",
        secondLine = "جامه کس سیه و دلق خود ازرق نکنیم",
        poet = "حافظ"
    ),
    PersianPoem(
        firstLine = "به حسن و خلق و وفا کس به یار ما نرسد",
        secondLine = "تو را در این سخن انکار کار ما نرسد",
        poet = "حافظ"
    ),
    PersianPoem(
        firstLine = "سعدیا مرد نکونام نمیرد هرگز",
        secondLine = "مرده آنست که نامش به نکویی نبرند",
        poet = "سعدی"
    ),
    PersianPoem(
        firstLine = "بنی‌آدم اعضای یکدیگرند",
        secondLine = "که در آفرینش ز یک گوهرند",
        poet = "سعدی"
    ),
    PersianPoem(
        firstLine = "برگ درختان سبز در نظر هوشیار",
        secondLine = "هر ورقش دفتریست معرفت کردگار",
        poet = "سعدی"
    ),
    PersianPoem(
        firstLine = "ای که دستت می‌رسد کاری بکن",
        secondLine = "پیش از آن کز تو نیاید هیچ کار",
        poet = "سعدی"
    ),
    PersianPoem(
        firstLine = "به راه بادیه رفتن به از نشستن باطل",
        secondLine = "وگر مراد نیابم به قدر وسع بکوشم",
        poet = "سعدی"
    ),
    PersianPoem(
        firstLine = "بیا تا قدر یکدیگر بدانیم",
        secondLine = "که تا ناگه ز یکدیگر نمانیم",
        poet = "مولانا"
    ),
    PersianPoem(
        firstLine = "توانا بود هر که دانا بود",
        secondLine = "ز دانش دل پیر برنا بود",
        poet = "فردوسی"
    ),
    PersianPoem(
        firstLine = "هر چه در این پرده نشانت دهند",
        secondLine = "گر نپسندی به از آنت دهند",
        poet = "نظامی گنجوی"
    ),
    PersianPoem(
        firstLine = "زندگی در صدف خویش گهر ساختن است",
        secondLine = "در دل شعله فرو رفتن و نگداختن است",
        poet = "اقبال لاهوری"
    ),
    PersianPoem(
        firstLine = "چشم‌ها را باید شست",
        secondLine = "جور دیگر باید دید",
        poet = "سهراب سپهری"
    )
)

fun getRandomPersianPoem(exclude: PersianPoem? = null): PersianPoem {
    val candidates = if (exclude != null && persianPoems.size > 1) {
        persianPoems.filter { it != exclude }
    } else {
        persianPoems
    }
    return candidates.random()
}
