بسته تصاویر MOSSIO AI — نسخه 0.1

محتویات:
- master/mossio_ai_icon_1024.png : فایل اصلی آیکون با وضوح بالا
- android/app/src/main/res/mipmap-*/ic_launcher.png : آیکون لانچر در اندازه‌های استاندارد
- android/app/src/main/res/mipmap-*/ic_launcher_round.png : نسخه گرد آیکون
- android/app/src/main/res/drawable-nodpi/mossio_ai_splash.png : تصویر عمودی شروع برنامه
- previews/ : پیش‌نمایش تصاویر

نکته:
این بسته فقط دارایی‌های تصویری است و هنوز داخل سورس برنامه ادغام نشده.
برای استفاده، پوشه android/app/src/main/res را با پوشه res پروژه ادغام کن.
سپس در AndroidManifest.xml نام آیکون برنامه را روی @mipmap/ic_launcher قرار بده.
تصویر splash فعلاً یک دارایی آماده است؛ نمایش آن در برنامه نیازمند اتصال به SplashScreen/Compose است.
