package ProcessScheduler;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

public class Scheduler {
	private String schedulerAlgorithm = null;
	private long timeQuantum = 0;
	private boolean quantumExpired = false;
	private Queue<ProcessControlBlock> readyQueue = null;
	private EventLog log = null;

	public Scheduler(Queue<ProcessControlBlock> readyQueue, String schedulerAlgorithm, long timeQuantum, EventLog log) {
		this.log = log;
		this.schedulerAlgorithm = schedulerAlgorithm;
		this.timeQuantum = timeQuantum;
		this.readyQueue = readyQueue;
	}

	public String getAlgorithm() {
		return this.schedulerAlgorithm;
	}

	public long getQuantum() {
		return this.timeQuantum;
	}

	public boolean getQuantumExpired() {
		return this.quantumExpired;
	}

	public Queue<ProcessControlBlock> getReadyQueue() {
		return readyQueue;
	}
	
	public EventLog getLog() {
		return this.log;
	}

	/**
	 * Method to add a pcb to ready queue. 
	 * 
	 * @param PCB
	 */
	public synchronized void addToReadyQueue(ProcessControlBlock PCB) {
		getReadyQueue().add(PCB);
	}

	/**
	 * Method to run algorithm corresponding to what the runtime arguments specify.
	 */
	public int runAlgorithm() {
		if (getAlgorithm().equalsIgnoreCase("FCFS")) {
			FCFS();
			return 1;
		} else if (getAlgorithm().equalsIgnoreCase("RR")) {
			RR();
			return 2;
		} else if (getAlgorithm().equalsIgnoreCase("Priority")) {
			priorityScheduling();
			return 3;
		}
		return -1;
	}
	
	public void priorityScheduling() {
	    if (!getReadyQueue().isEmpty()) {
	        getReadyQueue().stream()
	            .sorted(Comparator.comparingInt(ProcessControlBlock::getPriority).reversed())
	            .forEach(pcb -> {
	                getReadyQueue().remove(pcb);
	                pcb.setState("running");
	                getLog().add("Process " + pcb.getPID() + " is starting execution (Priority Scheduling)");

	                try {
	                    Thread.sleep(pcb.getCPUBurstTime());
	                } catch (InterruptedException e) {
	                    e.printStackTrace();
	                }

	                pcb.setState("terminated");
	                getLog().add("Process " + pcb.getPID() + " has completed execution (Priority Scheduling)");
	            });
	    }
	}

	/**
	 * First Come First Served algorithm.
	 */
	public void FCFS() {
	    System.out.println("Starting FCFS scheduling...");
	    while (!readyQueue.isEmpty()) {
	        ProcessControlBlock pcb = readyQueue.poll();
	        if (pcb == null) continue;
	        System.out.println("Processing: " + pcb.getPID());

	        CPU cpu = new CPU(pcb, log);
	        cpu.start();
	        try {
	            cpu.join();
	        } catch (InterruptedException e) {
	            Thread.currentThread().interrupt();
	        }

	        System.out.println("Completed: " + pcb.getPID());
	    }
	    System.out.println("FCFS scheduling completed.");
	}


	/**
	 * Round Robin algorithm.
	 */
	public void RR() {
		if (!getReadyQueue().isEmpty()) {
			ProcessControlBlock pcb = getReadyQueue().poll();
			pcb.setState("running");
	        getLog().add("Process " + pcb.getPID() + " is starting execution (Round Robin)");
	        long timeSlice = getQuantum();
	        long burstTime = pcb.getCPUBurstTime();
	        if (burstTime > timeSlice) {
	        	try {
	        		Thread.sleep(timeSlice);
	        	} catch (InterruptedException e) {
	        		e.printStackTrace();
	        	}
	        	pcb.setCPUBurstTime(burstTime - timeSlice);
	        	getReadyQueue().add(pcb);
	            getLog().add("Process " + pcb.getPID() + " did not finish within its time slice and is re-added to the ready queue");
	        } else {
	        	try {
	        		Thread.sleep(burstTime);
	        	} catch (InterruptedException e) {
	        		e.printStackTrace();
	        	}
	        	pcb.setState("terminated");
	            getLog().add("Process " + pcb.getPID() + " has completed execution (Round Robin)");
	        }
		}
	}
}
