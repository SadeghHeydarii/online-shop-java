# گزارش و شناسنامه فاز ۳ — معماری لایه‌ای و Git Workflow

**درس:** اصول طراحی نرم‌افزار  
**دانشگاه:** دانشگاه صنعتی امیرکبیر (دانشکده مهندسی کامپیوتر)  
**ترم:** پاییز ۱۴۰۵ (دی ۱۴۰۵)  
**استاد درس:** دکتر هانیه فلاح  
**سرتدریسیار:** امیرمحمد ذاکر  
**مخزن GitHub پروژه:** https://github.com/SadeghHeydarii/online-shop-java

---

## اعضای تیم

| نقش | نام و نام خانوادگی | نام کاربری GitHub | شاخه شخصی فاز ۳ | شماره دانشجویی |
| :--- | :--- | :--- | :--- | :--- |
| عضو اول | محمدصادق حیدری | `SadeghHeydarii` | `member-1` | `TODO` |
| عضو دوم | محمد عالی | `Mohammad-Aali-aut` | `member-2` | `TODO` |

> **یادآوری پیش از ادغام نهایی در `main`:** هر دو مقدار `TODO` در ستون شماره دانشجویی باید پیش از ارسال نهایی تکمیل شوند تا هیچ مقدار ناتمامی روی شاخه `main` باقی نماند.

---

## تقسیم وظایف فاز ۳ (معماری لایه‌ای و جریان کار Git)

| حوزه | سهم محمدصادق حیدری (`member-1`) | سهم محمد عالی (`member-2`) |
| :--- | :--- | :--- |
| **پیش‌نیاز مشترک (فاز ۰)** | پیاده‌سازی `DataAccessException` و تست واحد (`PR #14`, `PR #15`) | بازبینی و ادغام `PR #15` در `develop` و ساخت شاخه `member-2` |
| **مستندات و UML** | بازبینی PR مستندات و تأیید نهایی ادغام `member-2 -> develop` | جداول مسئولیت لایه‌ها (`layer-responsibility-tables.md`)، دیاگرام لایه‌ای (`layered-architecture.puml`)، همگام‌سازی ۴ دیاگرام PlantUML منسوخ، `docs/README.md`، `README.md` و کاور گزارش |
| **مخازن (`service.port` + `infrastructure.persistence`)** | ۶ مخزن: `Order`, `Product`, `Category`, `Coupon`, `Review`, `CheckoutSnapshot` + پرس‌وجوهای وضعیت سفارش و کاتالوگ + حذف `CategoryRepository.findAll()` | ۵ مخزن: `User`, `Credential`, `Session`, `PasswordReset`, `Cart` + قرارداد ۴بخشی + حذف `UserRepository.findAll()` و `CartRepository.findByUserId()` |
| **سرویس‌ها (`service` + `service.api`)** | `OrderFulfillmentService`, `CatalogQueryService`, `ReviewService` (ثبت امتیاز در مخزن کالا) | `AuthenticationService` (`InvalidInputException` در ورودی `null`)، `UserProfileService` و `AddressBookUseCase.AddressDraft`، `CartService` (حذف بررسی تکراری مالکیت از مخزن) |
| **لایه نمایش (`cli`)** | مدیریت مجزای `DataAccessException` و اصلاح مرز در `CatalogMenu`, `CheckoutMenuHandler`, `OrderHistoryMenuHandler`, `AdminCatalogHandler`, `AdminOrderHandler`, `AdminMenu` | حذف `IdGenerator` از `ProfileMenuHandler` و مدیریت مجزای `DataAccessException` با خروج ایمن در `GuestMenu`, `CustomerMenu`, `MainMenuController`, `CartMenuHandler`, `ProfileMenuHandler`, `ReviewMenuHandler` |
| **جریان کار Git و ادغام** | شاخه `member-1` و PRهای مستقیم `feature/* -> member-1` با merge commit (`PR #16`–`#19`) | شاخه `member-2` و PRهای مستقیم `feature/* -> member-2` با merge commit (`feature/layer-design`, `feature/auth-cart-repositories`, `feature/auth-profile-cart-layers`, `feature/docs-uml-and-readme`) |

---

## ارجاع به مستندات کلیدی فاز ۳

- [راهنمای اجرای پروژه و نگاشت لایه‌ها (`README.md`)](../../README.md)
- [مرکز مستندات پروژه (`docs/README.md`)](../README.md)
- [جداول تفکیک مسئولیت لایه‌ها (`layer-responsibility-tables.md`)](layer-responsibility-tables.md)
- [دیاگرام معماری لایه‌ای هدف (`layered-architecture.puml`)](layered-architecture.puml)
- [دیاگرام‌های UML همگام‌شده (`docs/uml/plantuml/`)](../uml/plantuml/)
