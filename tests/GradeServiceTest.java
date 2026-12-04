
package server;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import interfaces.StudentListener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import static org.junit.jupiter.api.Assertions.*;

class GradeServiceTest {

    private GradeServiceImpl service;

    @BeforeEach
    void setUp() throws RemoteException {
        service = new GradeServiceImpl();
    }

    @AfterEach
    void tearDown() throws Exception {
        service.shutdown();
        UnicastRemoteObject.unexportObject(service, true);
    }

    @Test
    void T01_submitMarkSuccessfully() throws Exception {
        service.submitMark("REQ001", "KYU001", "SPC2401", 78);

        assertEquals(78, service.getMark("KYU001", "SPC2401"));
    }

    @Test
    void T02_retrieveUnknownStudentMark() throws Exception {
        assertEquals(-1, service.getMark("UNKNOWN", "SPC2401"));
    }

    @Test
    void T03_rejectInvalidMark() {
        assertThrows(RemoteException.class,
            () -> service.submitMark("REQ002", "KYU001", "SPC2401", 150));
    }

    @Test
    void T04_rejectNegativeMark() {
        assertThrows(RemoteException.class,
            () -> service.submitMark("REQ003", "KYU001", "SPC2401", -5));
    }

    @Test
    void T05_ignoreDuplicateRequest() throws Exception {
        service.submitMark("REQ004", "KYU001", "SPC2401", 78);
        service.submitMark("REQ004", "KYU001", "SPC2401", 78);

        assertEquals(78, service.getMark("KYU001", "SPC2401"));
    }

    @Test
    void T06_storeDifferentStudentsMarks() throws Exception {
        service.submitMark("REQ005", "KYU001", "SPC2401", 78);
        service.submitMark("REQ006", "KYU002", "SPC2401", 85);

        assertEquals(78, service.getMark("KYU001", "SPC2401"));
        assertEquals(85, service.getMark("KYU002", "SPC2401"));
    }

    @Test
    void T07_storeDifferentUnitsMarks() throws Exception {
        service.submitMark("REQ007", "KYU001", "SPC2401", 78);
        service.submitMark("REQ008", "KYU001", "SPC2402", 90);

        assertEquals(78, service.getMark("KYU001", "SPC2401"));
        assertEquals(90, service.getMark("KYU001", "SPC2402"));
    }

    @Test
    void T08_subscribeSuccessfully() throws Exception {
        StudentListener listener = unitCode -> {};
        assertDoesNotThrow(
            () -> service.subscribe("KYU001", listener, 60000)
        );
    }

    @Test
    void T09_unsubscribeSuccessfully() throws Exception {
        StudentListener listener = unitCode -> {};
        service.subscribe("KYU001", listener, 60000);

        assertDoesNotThrow(() -> service.unsubscribe("KYU001"));
    }

    @Test
    void T10_publishMarksSuccessfully() throws Exception {
        service.submitMark("REQ009", "KYU001", "SPC2401", 78);

        assertDoesNotThrow(() -> service.publishMarks("SPC2401"));
    }

    @Test
    void T11_studentReceivesNotification() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        class TestListener extends UnicastRemoteObject
                implements StudentListener {

            TestListener() throws RemoteException {
                super(0);
            }

            @Override
            public void markPublished(String unitCode) {
                if (unitCode.equals("SPC2401")) {
                    latch.countDown();
                }
            }
        }

        TestListener listener = new TestListener();

        try {
            service.subscribe("KYU001", listener, 60000);
            service.submitMark("REQ010", "KYU001", "SPC2401", 78);
            service.publishMarks("SPC2401");

            assertTrue(latch.await(5, TimeUnit.SECONDS));
        } finally {
            UnicastRemoteObject.unexportObject(listener, true);
        }
    }
    
    @Test
void T12_handleConcurrentSubmissions() throws Exception {
    int numberOfClients = 20;

    ExecutorService executor =
            Executors.newFixedThreadPool(numberOfClients);

    CountDownLatch startSignal = new CountDownLatch(1);
    List<Future<?>> tasks = new ArrayList<>();

    try {
        for (int i = 1; i <= numberOfClients; i++) {
            final int studentNumber = i;

            tasks.add(executor.submit(() -> {
                try {
                    startSignal.await();

                    String studentId = "KYU" + studentNumber;
                    String requestId = "REQ" + studentNumber;

                    service.submitMark(
                        requestId,
                        studentId,
                        "SPC2401",
                        70 + studentNumber
                    );

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }

        startSignal.countDown();

        for (Future<?> task : tasks) {
            task.get();
        }

        for (int i = 1; i <= numberOfClients; i++) {
            assertEquals(
                70 + i,
                service.getMark("KYU" + i, "SPC2401")
            );
        }

    } finally {
        executor.shutdownNow();
    }
}
}