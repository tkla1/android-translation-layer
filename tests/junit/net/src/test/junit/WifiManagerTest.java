package test.junit;

import android.net.wifi.SupplicantState;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Parcel;
import android.telephony.SubscriptionManager;
import android.content.Context;
import android.test.InstrumentationTestCase;

public class WifiManagerTest extends InstrumentationTestCase {
	private static final int[][] LEVELS = {
		{-120, 0, 0, 0}, {-100, 0, 0, 0}, {-99, 0, 0, 0}, {-90, 0, 0, 0}, {-80, 1, 1, 0},
		{-70, 2, 2, 0}, {-60, 3, 2, 0}, {-56, 3, 2, 0}, {-55, 4, 3, 1}, {-40, 4, 3, 1},
	};

	public void testSignalLevelOfAStrength() {
		for (int[] row : LEVELS) {
			assertEquals("5 levels, " + row[0], row[1], WifiManager.calculateSignalLevel(row[0], 5));
			assertEquals("4 levels, " + row[0], row[2], WifiManager.calculateSignalLevel(row[0], 4));
			assertEquals("2 levels, " + row[0], row[3], WifiManager.calculateSignalLevel(row[0], 2));
		}
	}

	public void testUnknownSubscriptionHasNoSlot() {
		assertEquals(SubscriptionManager.INVALID_SIM_SLOT_INDEX, SubscriptionManager.getSlotIndex(SubscriptionManager.INVALID_SUBSCRIPTION_ID));
		assertEquals(SubscriptionManager.INVALID_SIM_SLOT_INDEX, SubscriptionManager.getSlotIndex(12345));
	}

	private WifiManager wifi() {
		return (WifiManager)getInstrumentation().getTargetContext().getSystemService(Context.WIFI_SERVICE);
	}

	public void testLocksCountTheirHolds() {
		WifiManager.WifiLock lock = wifi().createWifiLock("test");
		assertFalse(lock.isHeld());
		lock.acquire();
		lock.acquire();
		lock.release();
		assertTrue(lock.isHeld());
		lock.release();
		assertFalse(lock.isHeld());
		try {
			lock.release();
			fail("a release without a hold must throw");
		} catch (RuntimeException expected) {
		}
		WifiManager.MulticastLock multicast = wifi().createMulticastLock("test");
		multicast.setReferenceCounted(false);
		multicast.acquire();
		multicast.acquire();
		multicast.release();
		assertFalse(multicast.isHeld());
		multicast.release();
	}

	public void testSupplicantStateFollowsTheConnection() {
		WifiInfo info = wifi().getConnectionInfo();
		assertEquals(info.getIpAddress() != 0 ? SupplicantState.COMPLETED : SupplicantState.DISCONNECTED, info.getSupplicantState());
	}

	public void testSupplicantStateSurvivesAParcel() {
		for (SupplicantState state : SupplicantState.values()) {
			Parcel parcel = Parcel.obtain();
			parcel.writeParcelable(state, 0);
			parcel.setDataPosition(0);
			assertSame(state, parcel.readParcelable(SupplicantState.class.getClassLoader()));
			parcel.recycle();
		}
		assertTrue(SupplicantState.isValidState(SupplicantState.COMPLETED));
		assertFalse(SupplicantState.isValidState(SupplicantState.INVALID));
	}
}
