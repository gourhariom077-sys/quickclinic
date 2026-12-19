package com.springcorex.clinic.booking;

import com.springcorex.clinic.doctor.DoctorRepository;
import com.springcorex.clinic.patient.PatientRepository;
import com.springcorex.clinic.slot.SlotRepository;
import com.springcorex.clinic.slot.SlotRequest;
import com.springcorex.clinic.slot.SlotService;
import com.springcorex.clinic.slot.SlotStatus;
import com.springcorex.clinic.web.ConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@SpringBootTest
class BookingServiceTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2030, 1, 1, 0, 0);
    private static final AtomicInteger COUNTER = new AtomicInteger();

    @Autowired
    BookingService bookingService;
    @Autowired SlotService slotService;
    @Autowired SlotRepository slots;
    @Autowired
    BookingRepository bookings;
    @Autowired
    DoctorRepository doctors;
    @Autowired PatientRepository patients;

    private Long doctorId() {
        return doctors.findAll().get(0).getId();
    }

    private Long patient(int index) {
        return patients.findAll().get(index).getId();
    }


    private Long newSlot() {
        LocalDateTime start = BASE.plusMinutes(30L * COUNTER.incrementAndGet());
        return slotService.publish(doctorId(), new SlotRequest(start, start.plusMinutes(15))).id();
    }

    @Test
    void bookFreeSlot() {
        Long slotId = newSlot();

        BookingResponse b = bookingService.create(new BookingRequest(slotId, patient(0)), null);

        assertThat(b.status()).isEqualTo(BookingStatus.BOOKED);
        assertThat(slots.findById(slotId).orElseThrow().getStatus()).isEqualTo(SlotStatus.BOOKED);
    }

    @Test
    void sameKeyReturnsSameBooking() {
        Long slotId = newSlot();
        String key = "key-" + slotId;

        BookingResponse first = bookingService.create(new BookingRequest(slotId, patient(0)), key);
        long rowsBefore = bookings.count();
        BookingResponse second = bookingService.create(new BookingRequest(slotId, patient(0)), key);

        assertThat(second.id()).isEqualTo(first.id());
        assertThat(bookings.count()).isEqualTo(rowsBefore);   // कोई नई row नहीं बनी
    }

    @Test
    void cancelFreesSlotAndAllowsRebooking() {
        Long slotId = newSlot();
        BookingResponse b = bookingService.create(new BookingRequest(slotId, patient(0)), null);

        bookingService.cancel(b.id());

        Booking saved = bookings.findById(b.id()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(BookingStatus.CANCELLED);   // history बची है
        assertThat(saved.getActiveSlotId()).isNull();
        assertThat(slots.findById(slotId).orElseThrow().getStatus()).isEqualTo(SlotStatus.FREE);

        BookingResponse again = bookingService.create(new BookingRequest(slotId, patient(1)), null);
        assertThat(again.status()).isEqualTo(BookingStatus.BOOKED);
    }

    @Test
    void failedBookingRollsBackSlotChange() {
        Long slotId = newSlot();


        Booking ghost = new Booking();
        ghost.setSlot(slots.findById(slotId).orElseThrow());
        ghost.setPatient(patients.findById(patient(0)).orElseThrow());
        ghost.setSource(BookingSource.ONLINE);
        ghost.setActiveSlotId(slotId);
        ghost.setCreatedAt(LocalDateTime.now());
        bookings.saveAndFlush(ghost);

        assertThatThrownBy(() -> bookingService.create(new BookingRequest(slotId, patient(1)), null))
                .isInstanceOf(DataIntegrityViolationException.class);


        assertThat(slots.findById(slotId).orElseThrow().getStatus()).isEqualTo(SlotStatus.FREE);
    }

    @Test
    void twoThreadsOneSlotExactlyOneWins() throws Exception {
        Long slotId = newSlot();
        Long p1 = patient(0);
        Long p2 = patient(1);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);

        Future<Boolean> f1 = pool.submit(() -> tryBook(slotId, p1, ready, go));
        Future<Boolean> f2 = pool.submit(() -> tryBook(slotId, p2, ready, go));

        ready.await();      // both threads ready
        go.countDown();     // both started simultaneously

        boolean r1 = f1.get();
        boolean r2 = f2.get();
        pool.shutdown();

        assertThat(r1 ^ r2).isTrue();
        long active = bookings.findAll().stream()
                .filter(b -> slotId.equals(b.getActiveSlotId())).count();
        assertThat(active).isEqualTo(1);
    }

    private boolean tryBook(Long slotId, Long patientId, CountDownLatch ready, CountDownLatch go)
            throws InterruptedException {
        ready.countDown();
        go.await();
        try {
            bookingService.create(new BookingRequest(slotId, patientId), null);
            return true;
        } catch (ConflictException | ConcurrencyFailureException | DataIntegrityViolationException e) {
            return false;
        }
    }
}
