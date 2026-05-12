package org.cloudbus.cloudsim.examples;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.CloudletSchedulerTimeShared;
import org.cloudbus.cloudsim.Datacenter;
import org.cloudbus.cloudsim.DatacenterBroker;
import org.cloudbus.cloudsim.DatacenterCharacteristics;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.UtilizationModel;
import org.cloudbus.cloudsim.UtilizationModelFull;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.VmAllocationPolicySimple;
import org.cloudbus.cloudsim.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

public class RR {

    private static List<Cloudlet> cloudletList;
    private static List<Vm> vmlist;

    public static void main(String[] args) {

        Log.printLine("Starting Round Robin Scheduling...");

        try {

            // Initialize CloudSim
            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;

            CloudSim.init(num_user, calendar, trace_flag);

            // Create Datacenter
            Datacenter datacenter0 =
                createDatacenter("Datacenter_0");

            // Create Broker
            DatacenterBroker broker =
                createBroker();

            int brokerId = broker.getId();

            // Create VM List
            vmlist = new ArrayList<Vm>();

            int mips = 1000;
            long size = 10000;
            int ram = 512;
            long bw = 1000;
            int pesNumber = 1;
            String vmm = "Xen";

            // Create 5 VMs
            for(int i=0;i<5;i++){

                Vm vm = new Vm(
                    i,
                    brokerId,
                    mips,
                    pesNumber,
                    ram,
                    bw,
                    size,
                    vmm,
                    new CloudletSchedulerTimeShared()
                );

                vmlist.add(vm);
            }

            // Submit VM list
            broker.submitVmList(vmlist);

            // Create Cloudlets
            cloudletList =
                new ArrayList<Cloudlet>();

            long fileSize = 300;
            long outputSize = 300;

            UtilizationModel utilizationModel =
                new UtilizationModelFull();

            // Quantum size
            int quantum = 100000;

            int cloudletId = 0;

            // Simulated preemptive RR
            for(int i=0;i<5;i++){

                int totalLength =
                    400000 + (i*10000);

                while(totalLength > 0){

                    int chunk =
                        Math.min(
                            quantum,
                            totalLength
                        );

                    Cloudlet cloudlet =
                        new Cloudlet(
                            cloudletId++,
                            chunk,
                            pesNumber,
                            fileSize,
                            outputSize,
                            utilizationModel,
                            utilizationModel,
                            utilizationModel
                        );

                    cloudlet.setUserId(
                        brokerId
                    );

                    cloudletList.add(
                        cloudlet
                    );

                    totalLength -= chunk;
                }
            }

            // Submit cloudlets
            broker.submitCloudletList(
                cloudletList
            );

            // Round Robin VM Assignment
            int vmIndex = 0;

            for(Cloudlet clt :
                cloudletList){

                Vm cvm =
                    vmlist.get(vmIndex);

                broker.bindCloudletToVm(
                    clt.getCloudletId(),
                    cvm.getId()
                );

                vmIndex =
                    (vmIndex + 1)
                    % vmlist.size();
            }

            // Start Simulation
            CloudSim.startSimulation();

            CloudSim.stopSimulation();

            // Print Results
            List<Cloudlet> newList =
                broker.getCloudletReceivedList();

            printCloudletList(newList);

            Log.printLine(
                "Round Robin finished!"
            );

        } catch (Exception e) {

            e.printStackTrace();

            Log.printLine(
                "Unwanted errors happen"
            );
        }
    }

    // Create Datacenter
    private static Datacenter
    createDatacenter(String name) {

        List<Host> hostList =
            new ArrayList<Host>();

        List<Pe> peList =
            new ArrayList<Pe>();

        int mips = 1000;

        // Create 5 CPU cores
        for(int i=0;i<5;i++){

            peList.add(
                new Pe(
                    i,
                    new PeProvisionerSimple(
                        mips
                    )
                )
            );
        }

        int hostId = 0;
        int ram = 4096;
        long storage = 1000000;
        int bw = 10000;

        hostList.add(

            new Host(

                hostId,

                new RamProvisionerSimple(
                    ram
                ),

                new BwProvisionerSimple(
                    bw
                ),

                storage,

                peList,

                new VmSchedulerTimeShared(
                    peList
                )
            )
        );

        String arch = "x86";
        String os = "Linux";
        String vmm = "Xen";

        double time_zone = 10.0;
        double cost = 3.0;
        double costPerMem = 0.05;
        double costPerStorage = 0.001;
        double costPerBw = 0.0;

        LinkedList<Storage>
            storageList =
            new LinkedList<Storage>();

        DatacenterCharacteristics
            characteristics =
            new DatacenterCharacteristics(

                arch,
                os,
                vmm,
                hostList,
                time_zone,
                cost,
                costPerMem,
                costPerStorage,
                costPerBw
            );

        Datacenter datacenter = null;

        try {

            datacenter = new Datacenter(

                name,
                characteristics,
                new VmAllocationPolicySimple(
                    hostList
                ),
                storageList,
                0
            );

        } catch (Exception e) {

            e.printStackTrace();
        }

        return datacenter;
    }

    // Create Broker
    private static DatacenterBroker
    createBroker() {

        DatacenterBroker broker = null;

        try {

            broker =
                new DatacenterBroker(
                    "Broker"
                );

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }

        return broker;
    }

    // Print Results
    private static void
    printCloudletList(
        List<Cloudlet> list
    ) {

        int size = list.size();

        Cloudlet cloudlet;

        String indent = "    ";

        Log.printLine();

        Log.printLine(
            "========== OUTPUT =========="
        );

        Log.printLine(
            "Cloudlet ID"
            + indent + "STATUS"
            + indent + "Data center ID"
            + indent + "VM ID"
            + indent + "Time"
            + indent + "Start Time"
            + indent + "Finish Time"
        );

        DecimalFormat dft =
            new DecimalFormat("###.##");

        for(int i=0;i<size;i++){

            cloudlet = list.get(i);

            Log.print(
                indent
                + cloudlet.getCloudletId()
                + indent + indent
            );

            if(cloudlet.getCloudletStatus()
                == Cloudlet.SUCCESS){

                Log.print("SUCCESS");

                Log.printLine(

                    indent + indent
                    + cloudlet.getResourceId()

                    + indent + indent + indent
                    + cloudlet.getVmId()

                    + indent + indent
                    + dft.format(
                        cloudlet.getActualCPUTime()
                    )

                    + indent + indent
                    + dft.format(
                        cloudlet.getExecStartTime()
                    )

                    + indent + indent
                    + dft.format(
                        cloudlet.getFinishTime()
                    )
                );
            }
        }
    }
}
