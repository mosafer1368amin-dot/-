package com.example.ui

data class PersianPoem(
    val firstLine: String,
    val secondLine: String = "",
    val poet: String = ""
) {
    val fullText: String
        get() = if (secondLine.isBlank()) firstLine else "$firstLine\n$secondLine"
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
        firstLine = "چشم‌ها را باید شست",
        secondLine = "جور دیگر باید دید",
        poet = "سهراب سپهری"
    ),
    PersianPoem(
        firstLine = "صداقت، امانت‌داری و خوش‌قولی سرمایه‌ی ماندگار هر کار نیکوست.",
        poet = "سخن نیک"
    ),
    PersianPoem(
        firstLine = "روشنایی خانه و آرامش خیال شما، افتخار و دلگرمی همیشگی ماست.",
        poet = "خدمات برق ساختمان"
    ),
    PersianPoem(
        firstLine = "برکت روزی در انصاف، کار تمیز و رضایت قلبی مشتری است.",
        poet = "ضرب‌المثل ایرانی"
    ),
    PersianPoem(
        firstLine = "کار نیکو کردن از پر کردن است؛ ایمنی و دقت در اجرا اصل نخست ماست.",
        poet = "پند نیک"
    ),
    PersianPoem(
        firstLine = "از حسن اعتماد و انتخاب شما سپاسگزاریم؛ خانه‌تان همواره پرنور و پرروزی باد.",
        poet = "با سپاس"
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
