package tiptime

import com.example.tiptime.calculateTip
import org.junit.Test
import org.junit.Assert.assertEquals
import java.text.NumberFormat

class TipCalculatorTests  {
    @Test
    fun calculateTip_20PercentNoRoundup() {
        val amount = 10.0;
        val percent = 20.0;
        val expectedTip = NumberFormat.getCurrencyInstance().format(2)
        val actualTip = calculateTip(amount = amount, tipPercent = percent, false)
        assertEquals(expectedTip, actualTip);

    }
}