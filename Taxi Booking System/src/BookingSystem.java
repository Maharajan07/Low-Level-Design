import java.util.ArrayList;
import java.util.List;

import static java.lang.System.*;

public class BookingSystem {
    private List<Taxi> taxis;
    int bookingId = 1;

    BookingSystem (int taxiCount) {
        taxis = new ArrayList<>();
        for (int i=1; i<=taxiCount; i++) {
            taxis.add(new Taxi(i));
        }
    }

    private int calculateCharges(char pickup, char drop) {
        int distance = Math.abs(pickup - drop) * 15;
        int charges = 100;
        distance -= 5;
        charges += distance * 10;

        return charges;
    }

    Taxi findTaxi(char pickup, int pickupTime) {
        List<Taxi> freeTaxis = new ArrayList<>();

        for (Taxi t:taxis) {
            if (t.isFree(pickup, pickupTime)) {
                freeTaxis.add(t);
            }
        }
        if (freeTaxis.isEmpty()) {
            return null;
        }

        int minDistance = Integer.MAX_VALUE;
        for (Taxi t:freeTaxis) {
            int distance = Math.abs(pickup - t.getCurrentSpot());
            if (distance < minDistance) {
                minDistance = distance;
            }
        }

        List<Taxi> closest = new ArrayList<>();
        for (Taxi t:freeTaxis) {
            int distance = Math.abs(pickup - t.getCurrentSpot());
            if (distance == minDistance) {
                closest.add(t);
            }
        }

        Taxi selected = closest.get(0);
        for (Taxi t:closest) {
            if (t.getEarnings() < selected.getEarnings()) {
                selected = t;
            }
        }
        return selected;
    }

    void bookTaxi(Customer c) {
        Taxi selected = findTaxi(c.getPickup(), c.getPickTime());
        if (selected == null) {
            out.println("No Taxi is Available");
            return;
        }

        int travelTime = Math.abs(c.getPickup() - c.getDrop());
        int dropTime = c.getPickTime() + travelTime;
        int charge = calculateCharges(c.getPickup(), c.getDrop());

        Booking booking = new Booking(bookingId, dropTime, charge, c);
        bookingId++;

        selected.assignBookings(booking);
        selected.setFreeTime(dropTime);
        selected.setEarnings(selected.getEarnings() + charge);
        selected.setCurrentSpot(c.getDrop());

        out.println("Taxi-" + selected.getTaxiId() + " is allocated");
    }

    void displayTaxi() {
        out.println();
        for (Taxi t:taxis) {
            System.out.println("Taxi-" + t.getTaxiId() + " Earnings: " + t.getEarnings());
            System.out.println("BookingId\tCustomerId\tFrom\tTo\tPickupTime\tDropTime\tCharges");
            for (Booking b:t.getBookings()) {
                System.out.println(b.getBookingId()+"		    "+b.getCustomerId()
                        +"		    "+b.getPickupPoint()+"	    "+b.getDropPoint()
                        +"  "+b.getPickupTime()+"	        "+b.getDropTime()+"	        "
                        +b.getAmount());
            }
            System.out.println();
        }
    }
}
