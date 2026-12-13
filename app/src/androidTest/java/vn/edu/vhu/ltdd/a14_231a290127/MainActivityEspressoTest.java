package vn.edu.vhu.ltdd.a14_231a290127;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSubstring;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * BÀI NÂNG CAO 1: Kiểm thử giao diện tự động (Instrumented UI Test) với Espresso.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 *
 * Đặt tại: app/src/androidTest/java/vn/edu/vhu/ltdd/a14_231a290127/MainActivityEspressoTest.java
 * Chạy trên máy ảo hoặc thiết bị thật bằng lệnh: ./gradlew connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityEspressoTest {

    private ActivityScenario<MainActivity> scenario;

    @Before
    public void chuanBiMoiCa() {
        // Xóa CSDL cũ trước mỗi ca kiểm thử để luôn bắt đầu từ 4 bản ghi mẫu chuẩn
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase(DbHelper.DB_NAME);
        scenario = ActivityScenario.launch(MainActivity.class);
    }

    @After
    public void donDep() {
        if (scenario != null) {
            scenario.close();
        }
    }

    @Test
    public void manHinhChinh_hienThiThongTinCaNhanVaThongKeKhoiTao() {
        onView(withId(R.id.tvSinhVienInfo))
                .check(matches(isDisplayed()))
                .check(matches(withSubstring("Bùi Quang Duy")))
                .check(matches(withSubstring("231A290127")));

        // 4 sinh viên mẫu ban đầu: 8.8, 7.5, 6.5, 4.5 -> TB = 6.83 (Khá), Đạt 3/4 = 75.0%
        onView(withId(R.id.tvThongKe))
                .check(matches(isDisplayed()))
                .check(matches(withSubstring("Tổng: 4")))
                .check(matches(withSubstring("6.83")))
                .check(matches(withSubstring("75.0% (3/4)")));
    }

    @Test
    public void themSinhVienHopLe_danhSachTang1DongVaCapNhatTiLeDat() {
        onView(withId(R.id.fabThem)).perform(click());

        onView(withId(R.id.edtMaSv)).perform(typeText("2201234599"), closeSoftKeyboard());
        onView(withId(R.id.edtHoTen)).perform(replaceText("Phạm Minh Tuấn"), closeSoftKeyboard());
        onView(withId(R.id.edtLop)).perform(replaceText("CNTT K23"), closeSoftKeyboard());
        onView(withId(R.id.edtDiem)).perform(typeText("9.0"), closeSoftKeyboard());
        onView(withId(R.id.edtEmail)).perform(scrollTo(), typeText("tuan.pm@vhu.edu.vn"), closeSoftKeyboard());

        onView(withId(R.id.btnLuu)).perform(scrollTo(), click());

        // Quay về màn hình chính: tổng số tăng lên 5, số đạt 4/5 = 80.0%
        onView(withId(R.id.tvThongKe))
                .check(matches(withSubstring("Tổng: 5")))
                .check(matches(withSubstring("80.0% (4/5)")));
    }

    @Test
    public void nhapDiemSaiKieuChu_hienBaoLoiDoVaKhongCrash() {
        onView(withId(R.id.fabThem)).perform(click());

        onView(withId(R.id.edtMaSv)).perform(typeText("2201234588"), closeSoftKeyboard());
        onView(withId(R.id.edtHoTen)).perform(replaceText("Hoàng Gia Bảo"), closeSoftKeyboard());
        // Ca 3: gõ chữ "tám" vào ô điểm
        onView(withId(R.id.edtDiem)).perform(replaceText("tám"), closeSoftKeyboard());

        onView(withId(R.id.btnLuu)).perform(scrollTo(), click());

        // Phải hiện setError đúng thông báo từ ValidateUtil và không bị văng app
        onView(withId(R.id.edtDiem)).check(matches(hasErrorText("Điểm phải là số")));
    }

    @Test
    public void nhapMaSinhVienTrung_hienBaoLoiMaTrung() {
        onView(withId(R.id.fabThem)).perform(click());

        // Mã 2310290127 đã tồn tại trong dữ liệu mẫu
        onView(withId(R.id.edtMaSv)).perform(typeText("2310290127"), closeSoftKeyboard());
        onView(withId(R.id.edtHoTen)).perform(replaceText("Lê Quốc Khánh"), closeSoftKeyboard());
        onView(withId(R.id.edtDiem)).perform(typeText("8.0"), closeSoftKeyboard());

        onView(withId(R.id.btnLuu)).perform(scrollTo(), click());

        onView(withId(R.id.edtMaSv)).check(matches(hasErrorText("Mã sinh viên này đã tồn tại")));
    }
}
