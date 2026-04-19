package student;

import rs.etf.sab.operations.*;
import rs.etf.sab.tests.*;

public class StudentMain {
    
    public static void main(String[] args) {
        CityOperations cityOperations = new ns190109_CityOperations(); // Change this to your implementation.
        DistrictOperations districtOperations = new ns190109_DistrictOperations(); // Do it for all classes.
        CourierOperations courierOperations = new ns190109_CourierOperations(); // e.g. = new MyDistrictOperations();
        CourierRequestOperation courierRequestOperation = new ns190109_CourierRequestOperation();
        GeneralOperations generalOperations = new ns190109_GeneralOperations();
        UserOperations userOperations = new ns190109_UserOperations();
        VehicleOperations vehicleOperations = new ns190109_VehicleOperations();
        PackageOperations packageOperations = new ns190109_PackageOperations();

        TestHandler.createInstance(
                cityOperations,
                courierOperations,
                courierRequestOperation,
                districtOperations,
                generalOperations,
                userOperations,
                vehicleOperations,
                packageOperations);

        TestRunner.runTests();
    }

}
