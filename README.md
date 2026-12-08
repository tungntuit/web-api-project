# Web + API Automation Test

Project kiểm thử tự động cho **giao diện web** (Selenium) và **API** (REST Assured), viết bằng Java, chạy bằng TestNG, báo cáo bằng Allure và tự chạy trên GitHub Actions mỗi khi có code mới.

Tài liệu này viết cho các bạn **tester manual mới làm quen automation**. Không cần biết trước Java: làm lần lượt từ mục 3 đến mục 6 là chạy được test và đọc được báo cáo. Mục 8 trở đi hướng dẫn tự viết test.

> 📄 **Muốn xem tổng quan bằng hình trước?** Mở file [**docs/workflow-automation.pdf**](docs/workflow-automation.pdf) (7 trang). File có sơ đồ cấu trúc project, các bước máy chạy sau khi gõ `mvn clean test`, cách một test web và test API hoạt động bên trong, CI trên GitHub, và cách dò lỗi khi test fail.

---

## Mục lục

1. [Project này làm gì?](#1-project-này-làm-gì)
2. [Thuật ngữ cần biết](#2-thuật-ngữ-cần-biết)
3. [Cài đặt môi trường (làm một lần)](#3-cài-đặt-môi-trường-làm-một-lần)
4. [Lấy source code về máy](#4-lấy-source-code-về-máy)
5. [Chạy test](#5-chạy-test)
6. [Xem báo cáo Allure](#6-xem-báo-cáo-allure)
7. [Cấu trúc thư mục](#7-cấu-trúc-thư-mục)
8. [Đọc hiểu một test case: từ manual sang code](#8-đọc-hiểu-một-test-case-từ-manual-sang-code)
9. [Viết test mới](#9-viết-test-mới)
10. [Bộ khung dự án (`test.*`): data-driven từ file CSV](#10-bộ-khung-dự-án-test-data-driven-từ-file-csv)
11. [CI/CD: test tự chạy trên GitHub](#11-cicd-test-tự-chạy-trên-github)
12. [Xử lý lỗi thường gặp](#12-xử-lý-lỗi-thường-gặp)
13. [Quy tắc làm việc chung](#13-quy-tắc-làm-việc-chung)

---

## 1. Project này làm gì?

Những việc bạn vẫn làm tay khi test (mở trình duyệt, đăng nhập, bấm nút, kiểm tra kết quả, gửi request bằng Postman) được viết thành code để máy tự làm lại, nhanh và lần nào cũng giống nhau.

| Làm manual | Làm automation trong project này |
|---|---|
| Mở Chrome, gõ URL, đăng nhập | Selenium điều khiển Chrome/Edge làm y như vậy |
| Nhìn màn hình xem đúng không | Câu lệnh `Assert` so sánh kết quả thực tế với kết quả mong đợi |
| Chụp màn hình làm bằng chứng | Tự chụp ở mỗi bước verify, đính vào báo cáo |
| Gửi request bằng Postman | REST Assured gửi request, kiểm tra status code và body |
| Ghi kết quả vào Excel | Allure tạo báo cáo HTML có từng bước, ảnh, request/response |
| Chạy lại toàn bộ khi có bản build mới | GitHub Actions tự chạy mỗi lần có code mới |

### Trong repo có hai bộ test

| Bộ test | Thư mục | Test trên | Trạng thái |
|---|---|---|---|
| **Bộ demo** | `src/test/java/com/example/` | Web [saucedemo.com](https://www.saucedemo.com) và API [JSONPlaceholder](https://jsonplaceholder.typicode.com) (hai trang công khai dành cho luyện tập) | ✅ **Chạy được ngay.** CI đang chạy bộ này. Nên bắt đầu học từ đây. |
| **Bộ khung dự án** | `src/test/java/test/` | Web app Flutter và API Payment Hub của dự án thật | ⚠️ **Là khung mẫu.** Phải điền URL và tài khoản môi trường thật mới chạy được (xem [mục 10](#10-bộ-khung-dự-án-test-data-driven-từ-file-csv)). |

Bộ demo gồm 7 test:

| Test | Loại | Kiểm tra gì |
|---|---|---|
| Happy Case E2E (Chrome) | Web | Đăng nhập → thêm sản phẩm vào giỏ → thanh toán → thấy "Thank you for your order!" → đăng xuất |
| Happy Case E2E (Edge) | Web | Cùng luồng trên, chạy trên Edge (chạy song song với Chrome) |
| `GET /posts/1` | API | Lấy một bài viết theo id |
| `GET /posts` | API | Lấy danh sách bài viết |
| `POST /posts` | API | Tạo bài viết mới |
| `PUT /posts/1` | API | Cập nhật bài viết |
| `DELETE /posts/1` | API | Xóa bài viết |

---

## 2. Thuật ngữ cần biết

| Thuật ngữ | Giải thích ngắn |
|---|---|
| **Java** | Ngôn ngữ lập trình dùng để viết test. Project dùng Java 17. |
| **Maven** (`mvn`) | Công cụ tải thư viện và chạy test. Bạn sẽ gõ lệnh `mvn ...` nhiều nhất. File cấu hình là `pom.xml`. |
| **Selenium** | Thư viện điều khiển trình duyệt (click, gõ chữ, đọc nội dung...). |
| **WebDriver / driver** | Chương trình trung gian giữa Selenium và trình duyệt: `chromedriver` cho Chrome, `msedgedriver` cho Edge. Project tự tải, bạn không cần cài. |
| **REST Assured** | Thư viện gửi request API, giống Postman nhưng viết bằng code. |
| **TestNG** | Bộ khung chạy test: biết method nào là test, chạy theo thứ tự nào, chạy song song ra sao. |
| **Suite (file `testng-*.xml`)** | Danh sách test sẽ chạy trong một lần. Giống một test suite trong tool quản lý test case. |
| **Assert** | Câu lệnh kiểm tra. Ví dụ `Assert.assertEquals(thực tế, mong đợi)`. Sai là test **FAIL**. |
| **Locator** | Cách chỉ cho Selenium biết phần tử nào trên trang: theo `id`, `class`, `css`, `xpath`... |
| **Page Object** | Mỗi màn hình là một class Java chứa locator và thao tác của màn hình đó. Khi UI đổi, chỉ cần sửa đúng một chỗ. |
| **Headless** | Chạy trình duyệt ẩn, không hiện cửa sổ. Dùng trên CI hoặc khi không cần xem. |
| **Allure** | Công cụ tạo báo cáo HTML đẹp từ kết quả test. |
| **CI/CD, GitHub Actions** | Máy chủ của GitHub tự chạy test mỗi khi có người push code. |
| **Flaky test** | Test lúc pass lúc fail dù không đổi gì, thường do mạng chậm hoặc trang load chậm. |

---

## 3. Cài đặt môi trường (làm một lần)

Hướng dẫn dưới đây dành cho **Windows**. Cần cài 5 thứ:

| Phần mềm | Phiên bản | Tải ở đâu |
|---|---|---|
| Java JDK | **17** | [Adoptium Temurin 17](https://adoptium.net/temurin/releases/?version=17) (chọn Windows x64, file `.msi`) |
| Maven | 3.8 trở lên | [maven.apache.org/download.cgi](https://maven.apache.org/download.cgi) (file `apache-maven-x.x.x-bin.zip`) |
| Git | Bản mới nhất | [git-scm.com](https://git-scm.com/download/win) |
| Google Chrome | Bản mới nhất | Thường đã có sẵn |
| Microsoft Edge | Bản mới nhất | Có sẵn trên Windows |

Thêm một trình soạn code. Khuyên dùng **VS Code** cài [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack), hoặc **IntelliJ IDEA Community**.

### 3.1. Cài Java 17

1. Chạy file `.msi` vừa tải.
2. Ở bước chọn tính năng, bật **"Set JAVA_HOME variable"** và **"Add to PATH"**.
3. Mở **PowerShell mới** và kiểm tra:

   ```powershell
   java -version
   ```

   Kết quả phải có `version "17...`.

### 3.2. Cài Maven

Maven không có bộ cài, chỉ cần giải nén và khai báo đường dẫn:

1. Giải nén file zip vào một thư mục cố định, ví dụ `C:\tools\apache-maven-3.9.9`.
2. Bấm phím Windows, gõ **"Edit the system environment variables"** → **Environment Variables...**
3. Trong **User variables**, chọn `Path` → **Edit** → **New** → dán `C:\tools\apache-maven-3.9.9\bin` → OK.
4. Nếu bước 3.1 chưa tạo `JAVA_HOME`: bấm **New** ở User variables, tên `JAVA_HOME`, giá trị là thư mục cài JDK (ví dụ `C:\Program Files\Eclipse Adoptium\jdk-17.0.x-hotspot`).
5. **Đóng hết** cửa sổ PowerShell/VS Code, mở lại, rồi kiểm tra:

   ```powershell
   mvn -version
   ```

   Kết quả phải có `Apache Maven 3.x` và `Java version: 17...`.

### 3.3. Cài Git

Chạy bộ cài, cứ để mặc định và bấm Next. Kiểm tra:

```powershell
git --version
```

---

## 4. Lấy source code về máy

```powershell
cd $HOME\Downloads
git clone https://github.com/tungntuit/web-api-project.git
cd web-api-project
code .
```

Lệnh cuối mở project trong VS Code. Dùng IntelliJ thì chọn **File → Open** rồi chọn thư mục `web-api-project`.

Lần đầu push code, Git sẽ bật cửa sổ trình duyệt để đăng nhập GitHub. Cứ đăng nhập bình thường, **không dán token vào URL** của repo.

---

## 5. Chạy test

Mọi lệnh dưới đây gõ trong terminal, **đứng ở thư mục gốc của project** (nơi có file `pom.xml`). Trong VS Code, mở terminal bằng `` Ctrl+` ``.

### 5.1. Lệnh hay dùng

| Muốn chạy | Lệnh |
|---|---|
| **Tất cả** (web + API) | `mvn clean test` |
| Tất cả, trình duyệt chạy ẩn | `mvn clean test -Dheadless=true` |
| Chỉ web (Chrome + Edge song song) | `mvn clean test -DsuiteFile=src/test/resources/testng-web.xml` |
| Chỉ API | `mvn clean test -DsuiteFile=src/test/resources/testng-api.xml` |
| Một class test | `mvn clean test -Dtest=GetTest` |
| Một method trong class | `mvn clean test -Dtest=GetTest#testGetPostById` |
| Nhiều class | `mvn clean test -Dtest=GetTest,PostTest` |

Ghi chú:

- **Lần chạy đầu tiên sẽ lâu** (vài phút) vì Maven tải thư viện về máy. Từ lần sau chỉ mất khoảng 15–30 giây.
- Khi chạy bằng `-Dtest=...`, test web mặc định dùng **Chrome**. Muốn chạy Edge thì chạy theo suite.
- Luôn có chữ **`clean`** để xóa kết quả cũ. Nếu không, báo cáo sẽ lẫn kết quả của các lần chạy trước.
- Không bật headless thì sẽ thấy cửa sổ trình duyệt tự mở và tự thao tác. **Đừng click vào cửa sổ đó** khi test đang chạy.

### 5.2. Đọc kết quả trên terminal

Cuối output sẽ có dạng:

```
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

| Dòng | Ý nghĩa |
|---|---|
| `Tests run: 7` | Đã chạy 7 test |
| `Failures: 1` | 1 test có Assert sai: kết quả thực tế khác mong đợi, **có thể là bug** |
| `Errors: 1` | 1 test bị lỗi trước khi kịp kiểm tra (không mở được trình duyệt, mất mạng, sai code...) |
| `Skipped: 1` | 1 test bị bỏ qua, thường vì bước chuẩn bị (setUp) bị lỗi |
| `BUILD SUCCESS` | Tất cả pass |
| `BUILD FAILURE` | Có ít nhất 1 test fail hoặc lỗi. Kéo lên trên tìm dòng `<<< FAILURE!` để xem test nào và vì sao |

Test web có cơ chế **tự chạy lại 1 lần** khi fail, để loại trừ trường hợp fail do mạng chậm. Nếu chạy lại vẫn fail thì mới báo fail.

---

## 6. Xem báo cáo Allure

Báo cáo Allure dễ đọc hơn terminal nhiều. Có từng bước, ảnh chụp màn hình, request/response của API.

### 6.1. Xem trên máy mình

Sau khi chạy test xong:

```powershell
mvn allure:serve
```

Lệnh này tạo báo cáo và **tự mở trình duyệt**. Xem xong, quay lại terminal bấm `Ctrl+C` để tắt.

Muốn tạo file báo cáo để gửi cho người khác:

```powershell
mvn allure:report
```

Báo cáo nằm ở `target/site/allure-maven-plugin/`.

> ⚠️ **Đừng double-click file `index.html`.** Mở trực tiếp như vậy, báo cáo sẽ đứng ở chữ *Loading...* vì trình duyệt chặn đọc file local. Hãy dùng `mvn allure:serve`, hoặc nén cả thư mục rồi gửi cho người nhận tự mở bằng Allure.

### 6.2. Xem online (bản mới nhất từ CI)

Mỗi lần CI chạy xong, báo cáo được đưa lên:

**https://tungntuit.github.io/web-api-project/allure-report/**

### 6.3. Cách đọc báo cáo

| Tab | Dùng để |
|---|---|
| **Overview** | Xem tổng quan: biểu đồ pass/fail, tổng thời gian chạy |
| **Suites** | Xem test theo suite (Chrome, Edge, API GET...) |
| **Behaviors** | Xem test theo nghiệp vụ: Epic → Feature → Story, giống cách nhóm test case trong tool quản lý test |
| **Graphs** | Biểu đồ theo mức độ nghiêm trọng, thời gian chạy |

Bấm vào một test sẽ thấy:

- **Description**: mô tả test case gồm mục tiêu, dữ liệu, các bước, kết quả mong đợi. Viết theo đúng format test case manual.
- **Severity**: mức độ nghiêm trọng (Blocker, Critical, Normal...).
- **Test body**: từng bước đã chạy. Bước nào có ảnh thì bấm vào để xem.
- **Request / Response** (test API): toàn bộ URL, header, body đã gửi và đã nhận. Dùng làm bằng chứng khi báo bug.
- Nếu test fail: có thông báo lỗi và **ảnh chụp màn hình lúc fail**.

Ngoài Allure, kết quả còn được lưu vào file `test-results.db` (SQLite) ở thư mục gốc. Có thể mở bằng [DB Browser for SQLite](https://sqlitebrowser.org/) để xem lịch sử các lần chạy.

---

## 7. Cấu trúc thư mục

```
web-api-project/
├── pom.xml                         ← Cấu hình Maven: thư viện, phiên bản, cách chạy test
├── .github/workflows/ci.yml        ← Cấu hình CI trên GitHub Actions
├── docs/                           ← Tài liệu sơ đồ workflow (file PDF và bản gốc HTML)
│
├── src/main/java/com/example/
│   ├── config/ConfigReader.java    ← Đọc file config.properties
│   └── database/DatabaseHelper.java← Lưu kết quả test vào SQLite
│
├── src/test/java/com/example/      ← ★ BỘ DEMO (chạy được ngay)
│   ├── base/
│   │   ├── BaseWebTest.java        ← Mở/đóng trình duyệt, chụp màn hình, logout
│   │   ├── EdgeDriverResolver.java ← Tự tải msedgedriver cho Edge
│   │   └── RetryAnalyzer.java      ← Tự chạy lại test fail 1 lần
│   ├── pages/                      ← Page Object: mỗi màn hình một file
│   │   ├── LoginPage.java
│   │   ├── InventoryPage.java      ← Trang danh sách sản phẩm
│   │   ├── CartPage.java           ← Trang giỏ hàng
│   │   └── CheckoutPage.java       ← Trang thanh toán
│   ├── web/E2ETest.java            ← Test web: luồng mua hàng
│   └── api/                        ← Test API: Get, Post, Put, Delete
│
├── src/test/java/test/             ← BỘ KHUNG DỰ ÁN (xem mục 10)
│   ├── base/        ← BaseTest, BasePage, BaseApiTest, BaseLoginTest
│   ├── pages/       ← Page Object của app thật
│   ├── locators/    ← Locator tách riêng khỏi Page
│   ├── locale/      ← Text tiếng Anh/tiếng Việt cho nút, nhãn
│   ├── api/         ← Hàm gửi request, điền body, verify response
│   ├── tests/web/en ← Test web chạy giao diện tiếng Anh
│   ├── tests/web/vi ← Test web chạy giao diện tiếng Việt
│   ├── tests/api    ← Test API data-driven (dữ liệu từ CSV)
│   └── utils/       ← Đọc CSV/Excel/JSON, sinh dữ liệu ngẫu nhiên, ngày giờ
│
└── src/test/resources/
    ├── config.properties           ← Cấu hình bộ demo: URL, tài khoản
    ├── testng-all.xml              ← Suite chạy tất cả (mặc định)
    ├── testng-web.xml              ← Suite chỉ web
    ├── testng-api.xml              ← Suite chỉ API
    ├── config/                     ← Cấu hình bộ khung, theo môi trường
    │   ├── default.properties
    │   └── sit-dev-1.properties
    ├── suites/testng-web.xml       ← Suite của bộ khung
    ├── testdata/api/*.csv          ← Dữ liệu test API (mỗi dòng 1 test case)
    └── requestBodies/*.json        ← Mẫu body request API
```

Thư mục `target/` do Maven tạo ra khi chạy (code đã biên dịch, kết quả, báo cáo). Không commit thư mục này, xóa cũng không sao.

---

## 8. Đọc hiểu một test case: từ manual sang code

Lấy test luồng mua hàng trong `src/test/java/com/example/web/E2ETest.java`. Nếu viết dạng manual, nó sẽ như sau:

| Bước | Thao tác | Kết quả mong đợi |
|---|---|---|
| 1 | Mở https://www.saucedemo.com | Hiện trang đăng nhập |
| 2 | Nhập `standard_user` / `secret_sauce`, bấm LOGIN | |
| 3 | | Hiện trang **Products** |
| 4 | Bấm "Add to cart" ở Sauce Labs Backpack | Icon giỏ hàng hiện số **1** |
| 5 | Mở giỏ hàng | Có đúng **1** sản phẩm |
| 6 | Bấm Checkout, nhập thông tin, Continue, Finish | Hiện **"Thank you for your order!"** |
| 7 | Mở menu, bấm Logout | Quay về trang đăng nhập |

Phần code tương ứng (đã rút gọn):

```java
// Bước 1, 2: mở trang và đăng nhập
InventoryPage inventoryPage = new LoginPage(getDriver())
        .open(url)
        .enterUsername(username)
        .enterPassword(password)
        .clickLogin();

// Bước 3: kiểm tra trang Products hiện ra
Assert.assertTrue(inventoryPage.isLoaded(), "Trang Products không hiển thị");
screenshot("Login successful - Products page loaded");

// Bước 4: thêm vào giỏ, kiểm tra badge = 1
inventoryPage.addBackpackToCart();
Assert.assertEquals(inventoryPage.getCartBadgeText(), "1", "Badge phải là 1");

// ... tương tự cho các bước còn lại
```

Một vài điểm dễ nhận ra:

- **Mỗi bước manual là một dòng gọi hàm** có tên dễ hiểu: `enterUsername`, `clickLogin`, `addBackpackToCart`...
- **Mỗi "kết quả mong đợi" là một `Assert`**. Tham số cuối là câu báo lỗi khi fail.
- **`screenshot("...")`** chụp màn hình làm bằng chứng, hiện trong Allure.
- Các hàm như `clickLogin()` nằm trong file Page (`pages/LoginPage.java`). Trong đó mới có locator và thao tác thật:

  ```java
  private final By loginButton = By.id("login-button");   // locator

  public InventoryPage clickLogin() {
      driver.findElement(loginButton).click();              // thao tác
      return new InventoryPage(driver);                     // sau khi login sẽ sang trang Inventory
  }
  ```

- Phần mô tả test case nằm trong `@Description` ở đầu test. Hãy viết phần này kỹ như viết test case manual vì nó hiện trong báo cáo.

---

## 9. Viết test mới

### 9.1. Tìm locator bằng DevTools

1. Mở trang web cần test trên Chrome, **chuột phải vào phần tử → Inspect** (hoặc `F12`).
2. Xem HTML của phần tử được tô sáng. Chọn locator theo thứ tự ưu tiên:

   | Ưu tiên | Kiểu | Ví dụ HTML | Code |
   |---|---|---|---|
   | 1 | `id` | `<input id="user-name">` | `By.id("user-name")` |
   | 2 | `data-test`, `data-testid` | `<h3 data-test="error">` | `By.cssSelector("[data-test='error']")` |
   | 3 | `name` | `<input name="email">` | `By.name("email")` |
   | 4 | CSS selector | `<div class="title">` | `By.className("title")` hoặc `By.cssSelector(".title")` |
   | 5 | XPath | (khi không còn cách nào khác) | `By.xpath("//button[text()='Login']")` |

3. Kiểm tra locator: trong tab **Elements**, bấm `Ctrl+F` rồi gõ selector (ví dụ `#user-name` hoặc `[data-test='error']`). Ô tìm kiếm báo **"1 of 1"** là locator chuẩn, chỉ trúng đúng một phần tử.

> Tránh locator dài và phụ thuộc vị trí như `/html/body/div[2]/div/div[3]/button`. UI thay đổi một chút là hỏng.

### 9.2. Ví dụ: thêm test web "user bị khóa không đăng nhập được"

**Test case manual:**
Đăng nhập bằng `locked_out_user` / `secret_sauce` → hiện lỗi *"Epic sadface: Sorry, this user has been locked out."*

**Bước 1.** Xem Page đã có đủ thao tác chưa. `LoginPage` đã có `open`, `enterUsername`, `enterPassword`, `clickLogin` và `getErrorMessage` nên không cần thêm gì. Nếu thiếu, thêm locator và hàm mới vào file Page theo đúng mẫu của các hàm sẵn có.

**Bước 2.** Tạo file `src/test/java/com/example/web/LockedUserTest.java`:

```java
package com.example.web;

import com.example.base.BaseWebTest;
import com.example.config.ConfigReader;
import com.example.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Web Automation – Swag Labs (saucedemo.com)")
@Feature("Đăng nhập / Login")
public class LockedUserTest extends BaseWebTest {   // kế thừa BaseWebTest để tự mở/đóng trình duyệt

    @Test
    @Story("User bị khóa không đăng nhập được")
    @Description("""
            Step 1  : Open https://www.saucedemo.com
            Step 2  : Enter username = locked_out_user, password = secret_sauce → click LOGIN
            Expected: Error message "Epic sadface: Sorry, this user has been locked out." is displayed
            """)
    @Severity(SeverityLevel.CRITICAL)
    public void testLockedOutUserCannotLogin() {
        LoginPage loginPage = new LoginPage(getDriver());

        loginPage.open(ConfigReader.get("web.url"))
                 .enterUsername("locked_out_user")
                 .enterPassword("secret_sauce")
                 .clickLogin();

        String error = loginPage.getErrorMessage();
        screenshot("Error message displayed");

        Assert.assertEquals(error, "Epic sadface: Sorry, this user has been locked out.",
                "[FAIL] Thông báo lỗi không đúng");
    }
}
```

**Bước 3.** Chạy thử riêng test vừa viết:

```powershell
mvn clean test -Dtest=LockedUserTest
```

**Bước 4.** Muốn test này chạy cùng cả bộ (kể cả trên CI), thêm vào `src/test/resources/testng-all.xml`, ngay dưới các `<test>` web đang có:

```xml
<test name="Chrome – Locked user">
    <parameter name="browser" value="chrome"/>
    <classes>
        <class name="com.example.web.LockedUserTest"/>
    </classes>
</test>
```

Muốn chạy thêm trên Edge thì copy block trên, đổi `name` và đổi `value="chrome"` thành `value="edge"`.

### 9.3. Ví dụ: thêm test API

**Test case manual:**
Gửi `GET https://jsonplaceholder.typicode.com/users/1` → status `200`, `id` = 1, `name` = "Leanne Graham", `email` không rỗng.

Tạo file `src/test/java/com/example/api/GetUserTest.java`:

```java
package com.example.api;

import com.example.config.ConfigReader;
import io.qameta.allure.*;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("API Testing – JSONPlaceholder")
@Feature("GET")
public class GetUserTest {

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");   // lấy URL gốc từ config.properties
    }

    @Test
    @Story("GET /users/1 – Retrieve user by ID")
    @Description("""
            Send GET /users/1 → Verify:
              - Status code = 200
              - id = 1
              - name = "Leanne Graham"
              - email is not empty
            """)
    @Severity(SeverityLevel.NORMAL)
    public void testGetUserById() {
        given()
            .filter(new AllureRestAssured())       // ghi request/response vào báo cáo Allure
        .when()
            .get("/users/1")                       // gửi request
        .then()
            .statusCode(200)                       // kiểm tra status code
            .body("id",    equalTo(1))             // kiểm tra từng field trong body
            .body("name",  equalTo("Leanne Graham"))
            .body("email", not(emptyString()));
    }
}
```

Cách đọc phần `given / when / then`, giống viết test case theo kiểu BDD:

- **given**: điều kiện chuẩn bị (header, body, token...)
- **when**: hành động (gửi GET, POST, PUT, DELETE)
- **then**: kết quả mong đợi (status code, giá trị các field)

Cách lấy giá trị trong body JSON: `"id"` là field cấp 1; `"address.city"` là field lồng bên trong; `"[0].title"` là phần tử đầu của mảng; `"size()"` là số phần tử.

Chạy thử bằng `mvn clean test -Dtest=GetUserTest`, rồi thêm vào `testng-all.xml` và `testng-api.xml` giống mục 9.2.

### 9.4. Checklist trước khi gửi test mới

- [ ] Test chạy pass ít nhất 2 lần liên tiếp trên máy mình
- [ ] Có `@Description` mô tả đủ các bước và kết quả mong đợi
- [ ] Mỗi Assert có câu báo lỗi rõ ràng
- [ ] Có `screenshot(...)` ở các bước verify quan trọng (test web)
- [ ] Locator nằm trong file Page, không viết thẳng trong file test
- [ ] Không dùng `Thread.sleep`. Muốn đợi thì dùng `WebDriverWait` như các Page đang làm
- [ ] Đã thêm test vào file suite `.xml` nếu muốn CI chạy test đó
- [ ] **Không có mật khẩu, token hay dữ liệu khách hàng thật trong code** (xem [mục 13](#13-quy-tắc-làm-việc-chung))

---

## 10. Bộ khung dự án (`test.*`): data-driven từ file CSV

Bộ này dành cho **dự án thật**. Điểm hay nhất cho tester manual: **thêm test case API chỉ bằng cách thêm một dòng vào file CSV**, không cần viết code.

### 10.1. Chuẩn bị trước khi chạy

Bộ này **chưa chạy được ngay**. Cần:

1. **Điền thông tin môi trường** vào `src/test/resources/config/sit-dev-1.properties`:

   ```properties
   web.base.url=https://<url web của môi trường SIT>
   api.base.url=https://<url api của môi trường SIT>
   username=<tài khoản test>
   password=<mật khẩu test>
   ```

   > ⚠️ Repo này đang **public**. Đừng commit URL nội bộ, tài khoản hay mật khẩu thật. Điền ở máy mình để chạy và **không commit file đã điền**. Xem cách làm an toàn ở [mục 13](#13-quy-tắc-làm-việc-chung).

2. Mỗi môi trường là một file `.properties` trong `config/`. Muốn có thêm môi trường `uat` thì tạo `config/uat.properties` và chạy với `-Dprofile=uat`. File `default.properties` luôn được đọc trước, sau đó file của môi trường ghi đè lên.

3. Những phần đang làm dở:
   - `PremiumRedirectionTest`, `PremiumPage` và `PremiumLocator` vẫn còn trống.
   - `AutoExchangeRateTest` và `DomesticTransferTest` cần file dữ liệu `testdata/api/Data_AutoExchangeRate.csv` và `testdata/api/Data_DomesticTransfer.csv`. Hai file này hiện không có trong repo (file cũ chứa thông tin đăng nhập thật nên đã bị xóa). Phải tạo lại bằng **dữ liệu test**, không chứa mật khẩu hay dữ liệu khách hàng thật.
   - `LoginLocator.ERROR_MSG` chưa có locator.
   - `DatabaseManager` (kết nối Oracle/MySQL/SQL Server) cần thêm thư viện JDBC tương ứng vào `pom.xml` mới dùng được.

**Lệnh chạy:**

```powershell
mvn clean test -DsuiteFile=src/test/resources/suites/testng-web.xml -Dprofile=sit-dev-1
```

Thêm `-Dheadless=true` để chạy ẩn. Bộ khung tự chạy lại test fail **tối đa 2 lần**.

### 10.2. Test web đa ngôn ngữ (EN/VI)

- Đặt test trong `tests/web/en/` thì test tự chạy giao diện **tiếng Anh**; đặt trong `tests/web/vi/` thì chạy **tiếng Việt**. Không cần cấu hình thêm.
- Text của nút, nhãn khai báo **một lần** trong `locale/Keyword.java`:

  ```java
  LOG_IN   ("Sign in",  "Đăng nhập"),
  CONFIRM  ("Confirm",  "Xác nhận"),
  ```

- Trong Page, tìm phần tử theo **từ khóa** thay vì text cứng, nên cùng một code dùng được cho cả hai ngôn ngữ:

  ```java
  click(byButton(Keyword.LOG_IN));               // tự hiểu là "Sign in" hoặc "Đăng nhập"
  sendKeys(byInput(Keyword.PASSWORD), password);
  ```

- App là **Flutter Web**. Hàm `navigateTo()` trong `BaseTest` đã tự bật chế độ accessibility của Flutter để Selenium nhìn thấy các phần tử (thẻ `flt-semantics`).

### 10.3. Test API bằng file CSV

Ví dụ `tests/api/AutoExchangeRateTest.java`: class này chỉ có vài dòng, **mỗi dòng trong file CSV là một test case**.

```
src/test/resources/testdata/api/Data_AutoExchangeRate.csv   ← dữ liệu, mỗi dòng 1 test case (cần tạo lại, xem 10.1)
src/test/resources/requestBodies/HUBAutoExchangeRate.json   ← mẫu body request
```

Dòng đầu file CSV là tên cột. Ví dụ một file tối thiểu:

```csv
ID,TestCase,ENDPOINT,AUTH,Flat,responseCode,ObjectRepo,RequestBody,channel,currencyBuy,currencySell,amountBuy
1,Exchange USD to VND successfully,/pmhub/entry/api/v1/sell-foreign/auto,,Success,Success,HUBAutoExchangeRate,,OCM,USD,VND,100.00
2,Missing currencyBuy,/pmhub/entry/api/v1/sell-foreign/auto,,Bad request,,HUBAutoExchangeRate,,OCM,REMOVE,VND,100.00
```

Ví dụ trên chỉ để minh họa định dạng. File thật cần **đủ cột cho mọi chỗ `${...}`** trong body mẫu. Chỗ nào không có cột tương ứng (và không thuộc nhóm giá trị tự sinh bên dưới) sẽ bị gửi đi nguyên văn, ví dụ `"cifNo": "${cifNo}"`.

Cột `AUTH` để trống thì request được gửi đi không kèm header `Authorization`. **Không ghi giá trị `AUTH` thật vào file rồi commit.**

**Các cột quan trọng trong CSV:**

| Cột | Ý nghĩa |
|---|---|
| `ID` | Số thứ tự |
| `TestCase` | Tên test case, hiện trong báo cáo |
| `ENDPOINT` | Đường dẫn API, ví dụ `/pmhub/entry/api/v1/sell-foreign/auto` |
| `AUTH` | Giá trị header `Authorization` |
| `Flat` | **Kết quả mong đợi về HTTP status** (xem bảng dưới) |
| `responseCode` | Giá trị field `responseCode` mong đợi trong body trả về |
| `ObjectRepo` | Tên file mẫu trong `requestBodies/` (không có đuôi `.json`) |
| `RequestBody` | (Không bắt buộc) Viết body riêng cho dòng này. Có giá trị thì dùng nó thay cho file mẫu |
| Các cột còn lại | Giá trị điền vào chỗ `${tên_cột}` trong body mẫu |

**Cách điền body:** trong file mẫu có `"currencyBuy": "${currencyBuy}"`, chương trình sẽ thay `${currencyBuy}` bằng giá trị ở cột `currencyBuy` của dòng đó.

**Giá trị đặc biệt** để test validate field:

| Ghi trong ô CSV | Body gửi đi sẽ là | Dùng để test |
|---|---|---|
| `USD` (giá trị bình thường) | `"currencyBuy": "USD"` | Trường hợp bình thường |
| `N/A` hoặc để trống | `"custName": ""` | Field rỗng |
| `NULL` | `"custName": null` | Field null |
| `REMOVE` | (xóa hẳn field khỏi body) | Thiếu field |

**Giá trị tự sinh:** để các chỗ sau trong body mẫu, chương trình tự điền giá trị mới mỗi lần chạy:

| Placeholder | Giá trị | Ví dụ |
|---|---|---|
| `${requestDateTime}` | Ngày giờ hiện tại | `20261208223015.123` |
| `${requestID}` (chữ **ID** viết hoa) | UUID ngẫu nhiên | `3f2b9c1e-...` |
| `${stanId}` | `IB` + 9 số ngẫu nhiên | `IB482019375` |
| `${timestamp}` | Số giây tính từ 1970 (Unix time) | `1796743974` |
| `${isoTimestamp}` | Ngày giờ dạng ISO | `2026-12-08T22:30:15.123+07:00` |
| `${mobilePhone}` | `09` + 8 số ngẫu nhiên | `0912345678` |

> ⚠️ Giá trị chỉ được tự sinh khi file CSV **không có cột** trùng tên. Nếu CSV có cột đó mà ô để trống, field sẽ bị gửi đi là chuỗi rỗng `""`. Muốn dùng giá trị tự sinh thì **xóa hẳn cột đó** khỏi CSV.

**Cột `Flat` → HTTP status mong đợi:**

| `Flat` | Status |
|---|---|
| `Success` | 200 |
| `Bad request` | 400 |
| `Unauthorize` | 401 |
| `No Authorize` | 403 |
| `Not found url` | 404 |
| `Conflict`, `Duplicate Transmission`, `Duplicate Transaction` | 409 |
| `Skip` | Bỏ qua test case này |
| `Not run` | Không chạy test case này |

**Thêm test case API mới:**

1. Mở file CSV bằng Excel (hoặc VS Code).
2. Copy một dòng gần giống, dán xuống cuối, đổi `ID`, `TestCase` và các giá trị cần test.
3. Điền `Flat` và `responseCode` mong đợi.
4. Lưu lại **đúng định dạng CSV UTF-8**. Trong Excel chọn **File → Save As → "CSV UTF-8 (Comma delimited)"**, nếu không thì chữ tiếng Việt sẽ bị lỗi.

Thêm API mới hoàn toàn: tạo file mẫu body trong `requestBodies/`, tạo file CSV trong `testdata/api/`, rồi copy `AutoExchangeRateTest.java` thành class mới và đổi tên file CSV bên trong.

---

## 11. CI/CD: test tự chạy trên GitHub

File cấu hình: `.github/workflows/ci.yml`.

### 11.1. Khi nào CI chạy?

- Có người **push** code lên nhánh `main`
- Có **Pull Request** vào `main`
- **Chạy tay**: trên GitHub vào tab **Actions** → chọn **"CI – Web & API Automation"** → bấm **Run workflow**

### 11.2. CI làm gì?

1. Cài Java 17, Chrome, Edge trên máy Ubuntu của GitHub
2. Chạy toàn bộ `testng-all.xml` ở chế độ headless
3. Tạo báo cáo Allure, lưu thành **Artifact** (giữ 30 ngày)
4. Gửi **email** tóm tắt kết quả (tổng, pass, fail, broken) cho chủ repo
5. Đưa báo cáo lên GitHub Pages: https://tungntuit.github.io/web-api-project/allure-report/

### 11.3. Xem kết quả

- Vào tab **Actions** của repo, bấm vào lần chạy muốn xem.
- Tải báo cáo: kéo xuống mục **Artifacts** → `allure-report-build-<số>`.

> ⚠️ **Dấu ✅ xanh trên GitHub chưa có nghĩa là mọi test đều pass.** Bước chạy test được cấu hình "lỗi vẫn chạy tiếp" để luôn tạo được báo cáo và gửi email. Muốn biết kết quả thật, xem **số Failed/Broken trong email hoặc trong báo cáo Allure**.

---

## 12. Xử lý lỗi thường gặp

| Lỗi / hiện tượng | Nguyên nhân | Cách xử lý |
|---|---|---|
| `'mvn' is not recognized...` | Chưa thêm Maven vào `Path`, hoặc chưa mở lại terminal | Làm lại [mục 3.2](#32-cài-maven), **đóng hẳn** VS Code/PowerShell rồi mở lại |
| `JAVA_HOME is not defined correctly` | Chưa đặt hoặc đặt sai `JAVA_HOME` | Trỏ `JAVA_HOME` vào thư mục JDK 17 (thư mục chứa `bin`, **không** phải chính thư mục `bin`) |
| `invalid target release: 17` | Máy đang dùng Java cũ hơn 17 | Cài JDK 17, sửa `JAVA_HOME`. Kiểm tra lại bằng `mvn -version` |
| `COMPILATION ERROR` | Code có lỗi cú pháp (thiếu `;`, sai tên class, thiếu `import`...) | Đọc dòng `[ERROR] /đường/dẫn/File.java:[dòng,cột]` để biết lỗi ở đâu |
| `NoSuchElementException`, `TimeoutException` | Không tìm thấy phần tử: locator sai, UI đã đổi, hoặc trang load chậm | Kiểm tra locator bằng DevTools (mục 9.1). Xem ảnh lúc fail trong Allure |
| `SessionNotCreatedException` | Trình duyệt không mở được | Cập nhật Chrome/Edge lên bản mới nhất. Đóng bớt cửa sổ trình duyệt đang chạy rồi chạy lại |
| Test Edge lỗi lúc tải driver | Máy không vào được `msedgedriver.microsoft.com` (mạng công ty chặn, VPN...) | `EdgeDriverResolver` tải driver từ địa chỉ này và lưu ở `%USERPROFILE%\.cache\edgedriver\`. Thử mạng khác, hoặc nhờ IT mở domain này |
| Báo cáo Allure đứng ở *Loading...* | Mở `index.html` bằng double-click | Dùng `mvn allure:serve` (mục 6.1) |
| Báo cáo có cả kết quả cũ | Chạy thiếu `clean` | Luôn chạy `mvn clean test` |
| Log tiếng Việt trong terminal bị lỗi font (`Kh?i t?o`) | Terminal Windows không hiển thị được tiếng Việt | Không ảnh hưởng kết quả test. Xem nội dung trong báo cáo Allure |
| Lúc pass lúc fail (flaky) | Mạng hoặc trang web chậm | Test web đã tự chạy lại 1 lần. Nếu vẫn hay fail, báo người phụ trách để thêm bước chờ hợp lý |
| Chạy test từ VS Code/IntelliJ thì báo cáo thiếu các bước | Chạy từ IDE không nạp agent mà Allure cần để ghi bước | Chạy bằng lệnh `mvn` trong terminal |

Vẫn không xử lý được: chụp **toàn bộ output lỗi trong terminal** (từ chỗ `<<< FAILURE!` trở xuống) và gửi vào nhóm.

---

## 13. Quy tắc làm việc chung

### 13.1. Bảo mật: quan trọng nhất

Repo đang **public**: ai trên Internet cũng đọc được, kể cả **lịch sử commit cũ**. Xóa ở commit sau không làm mất dữ liệu ở commit trước.

- ❌ **Không** commit mật khẩu, token, header `Authorization` thật (kể cả dạng `Basic xxx`, vì base64 giải mã ra được ngay)
- ❌ **Không** commit URL hệ thống nội bộ, thông tin database thật
- ❌ **Không** commit dữ liệu khách hàng thật (tên, số tài khoản, CIF...). Chỉ dùng dữ liệu test
- ❌ **Không** dán token vào URL của Git (`https://<token>@github.com/...`)
- ✅ Thông tin bí mật chỉ để trên máy mình, hoặc truyền lúc chạy: `mvn test -Dpassword=...` (giá trị truyền bằng `-D` được ưu tiên hơn giá trị trong file config)
- ✅ Trên CI, dùng **GitHub Secrets** (Settings → Secrets and variables → Actions)
- Lỡ commit thông tin bí mật: **báo ngay** cho người phụ trách để đổi mật khẩu/thu hồi token. Không tự xóa rồi im lặng

### 13.2. Quy trình đưa code lên

```powershell
git checkout main
git pull                                   # lấy code mới nhất
git checkout -b test/ten-chuc-nang         # tạo nhánh riêng, ví dụ test/locked-user
# ... viết test, chạy pass trên máy ...
git status                                 # xem file nào đã thay đổi, kiểm tra không có file lạ
git add src/test/java/com/example/web/LockedUserTest.java
git commit -m "test: add locked-out user login test"
git push -u origin test/ten-chuc-nang
```

Sau đó lên GitHub tạo **Pull Request** vào `main`. CI sẽ tự chạy trên Pull Request. Đợi CI chạy xong, xem báo cáo, rồi nhờ người review.

- Commit message dùng tiếng Anh, bắt đầu bằng `test:`, `fix:`, `feat:`, `docs:`
- Chỉ `git add` file mình đã sửa. **Tránh `git add .`** vì dễ commit nhầm file rác hoặc file chứa mật khẩu
- Không push thẳng lên `main`
