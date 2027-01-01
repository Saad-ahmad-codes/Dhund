# Dhund

Scrolling apps ke liye time limit, jo khatam hone par screen ko barf bana deti hai.

## Kaise kaam karta hai
1. Instagram, YouTube, TikTok, Facebook ya Snapchat kholein.
2. 5, 10 ya 15 minute chunein.
3. Aakhri 1 minute mein kinaron se barf aana shuru hoti hai.
4. Time khatam: screen jam jati hai. 15 minute ka cooldown.

## APK banana (Android Studio ke baghair)
1. Yeh saari files GitHub repo mein daalein (`.github` folder samet).
2. Repo ka **Actions** tab kholein, **Build APK** ke poora hone ka intezar karein.
3. Run ke neeche **dhund-apk** download karke unzip karein.
4. `app-debug.apk` phone par install karein.

## Setup
App kholein, Accessibility settings mein Dhund ko ON karein.
Agar "Restricted setting" aaye: Settings > Apps > Dhund > menu (3 dots) > Allow restricted settings.

## Privacy
Accessibility permission se sirf yeh dekha jata hai ke kaunsi app khuli hai. App ke paas internet permission nahi hai.

## Abhi ki limitations
- Poora YouTube count hota hai, sirf Shorts nahi.
- User service band karke barf se bach sakta hai.
- Har build ki signing key alag hai, is liye update se pehle purani app uninstall karein.
