# App Hider (No Ads) v2.1

সম্পূর্ণ বিজ্ঞাপনমুক্ত Android App Hider + Disguise + Biometric + Accessibility।

## ফিচার

### 1. Disguise Mode (ক্যালকুলেটর)
- লঞ্চারে অ্যাপটি **Calculator** হিসেবে দেখাবে।
- **কোনো ডিফল্ট সিক্রেট কোড নেই**।
- প্রথমবার অ্যাপ খুললে আপনাকে PIN + নিজের Secret Code সেট করতে হবে।
- এরপর Calculator-এ আপনার সেট করা কোড টাইপ করলে আসল App Hider খুলবে।

### 2. Biometric / Fingerprint Lock
- PIN-এর পাশাপাশি Fingerprint / Face Unlock।

### 3. Accessibility Service
- Stronger hiding (Recent Apps ইত্যাদি)।

### 4. No Ads
- কোনো বিজ্ঞাপন বা থার্ড-পার্টি SDK নেই।

## ব্যবহার

1. অ্যাপ ইনস্টল করুন → লঞ্চারে **Calculator** দেখাবে।
2. প্রথমবার খুললে **First Setup** স্ক্রিন আসবে:
   - PIN সেট করুন (৪-৬ ডিজিট)
   - Secret Code সেট করুন (যেকোনো, যেমন `8888=` বা `99+99=`)
3. সেভ করার পর Calculator খুলবে।
4. Calculator-এ আপনার Secret Code টাইপ করুন → PIN/Biometric দিয়ে আনলক।
5. Settings থেকে পরে Secret Code বা PIN পরিবর্তন করতে পারবেন।

## বিল্ড

Android Studio → Open `AppHiderNoAds` → Build APK।

---

## GitHub-এ আপলোড + অটো APK বিল্ড

1. GitHub-এ নতুন **Repository** তৈরি করুন (Public বা Private)।
2. এই প্রজেক্টের সব ফাইল আপলোড করুন (বা `git push` করুন)।
3. Repository-তে গিয়ে **Actions** ট্যাব খুলুন।
4. **Build APK** ওয়ার্কফ্লো অটো রান হবে (অথবা **Run workflow** বাটনে ক্লিক করুন)।
5. বিল্ড শেষ হলে **Artifacts** সেকশনে `AppHider-NoAds-Debug-APK` দেখাবে → ডাউনলোড করুন।

### লোকাল থেকে GitHub-এ পাঠানোর কমান্ড (ঐচ্ছিক):
```bash
cd AppHiderNoAds
git init
git add .
git commit -m "Initial commit - App Hider No Ads"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
git push -u origin main
```
