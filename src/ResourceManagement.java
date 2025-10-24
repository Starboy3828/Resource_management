import java.io.*;
import java.util.*;

/* ResourceManagement
 *
 * Stores the information needed to decide which items to purchase for the given budget and departments
 */
public class ResourceManagement
{
    private PriorityQueue<Department> departmentPQ; /* priority queue of departments */
    private List<Department> allDepartments; /* added list of department names */
    private Double remainingBudget;                 /* the budget left after purchases are made (should be 0 after the constructor runs) */
    private Double budget;                          /* the total budget allocated */


  public static void printNames( )
  {

    System.out.println("This solution was completed by:");
    System.out.println("Caleb Jeschke");
    System.out.println("N/A");
  }


  public ResourceManagement( ArrayList<String> fileNames, Double budget )
  {
    this.budget = budget;
    this.remainingBudget = budget;
    this.departmentPQ = new PriorityQueue<>();
    this.allDepartments = new ArrayList<>();
    for(String fileName : fileNames){
      Department dept = new Department(fileName);
      allDepartments.add(dept);
      departmentPQ.add(dept);

    }
    /* Create a department for each file listed in fileNames */

  }
  

  public void findAndPrintBudget(  ){
    /* Simulate the algorithm from the PDF */
    allocateBudget(  );
    System.out.print( "\n\n" );
    
    /* Summary of how the budget was distributed to the departments */
    printSummaryOfDistribution(  );
  } 


  private void allocateBudget(  ){
    System.out.println("ITEMS PURCHASED");
    System.out.println("----------------------------");
    while(remainingBudget > 0 && !departmentPQ.isEmpty()){
      Department dept = departmentPQ.poll();
      while(!dept.itemsDesired.isEmpty() && dept.itemsDesired.peek().price >remainingBudget){
        dept.itemsRemoved.add(dept.itemsDesired.poll());
      }
    if(dept.itemsDesired.isEmpty()){
      double scholarship = Math.min(1000.0, remainingBudget);
      Item scholarshipItem = new Item("Scholarship", scholarship);
      dept.itemsReceived.add(scholarshipItem);
      dept.priority += scholarship;
      remainingBudget -=scholarship;
      String price = String.format("$%.2f", scholarship);
      System.out.printf("Department of %-30s - %-30s - %30s\n", dept.name, "SCHOLARSHIP", price);
    }else{
      Item nextItem = dept.itemsDesired.poll();
      dept.itemsReceived.add(nextItem);
      dept.priority+= nextItem.price;
      remainingBudget -= nextItem.price;
      String price = String.format("$%.2f", nextItem.price);
      System.out.printf("Department of %-30s - %-30s - %30s\n", dept.name, nextItem.name, price);
    }
    if (remainingBudget > 0){
      departmentPQ.add(dept);
    }
    }
    /* Simulate the algorithm for picking the items to purchase */
    /* Print a record of each item as they are purchased (see PDF and sample output for example tables) */

  } 


  private void printSummaryOfDistribution(  ) {
    System.out.println("\nSUMMARY OF DISTRIBUTION");
    System.out.println("----------------------------");
    List<Department> departments = new ArrayList<>(allDepartments);

    Collections.sort(departments, new Comparator<Department>() {
      @Override
      public int compare(Department d1, Department d2) {
        return Double.compare(d1.priority, d2.priority);
      }
    });

    for (Department dept : departments) {
      System.out.println("Department of " + dept.name);
      System.out.printf("Total Spent       = $%.2f\n", dept.priority);
      double percent = (dept.priority / budget) * 100;
      System.out.printf("Percent of Budget = %.2f%%\n", percent);
      System.out.println("----------------------------");


      if (!dept.itemsReceived.isEmpty()) {
        System.out.println("ITEMS RECEIVED");
        for (Item item : dept.itemsReceived) {
          String price = String.format("$%.2f", item.price);
          System.out.printf("%-30s - %22s\n", item.name, price);
        }
        System.out.println();
      }


      while (!dept.itemsDesired.isEmpty()) {
        dept.itemsRemoved.add(dept.itemsDesired.poll());
      }
      if(dept.itemsRemoved.isEmpty()){
      System.out.println("ITEMS NOT RECEIVED\n\n");}
      else if(!dept.itemsRemoved.isEmpty()) {
        System.out.println("ITEMS NOT RECEIVED");
        for (Item item : dept.itemsRemoved) {
          String price = String.format("$%.2f", item.price);
          System.out.printf("%-30s - %22s\n", item.name, price);
        }

        System.out.println("\n");
      }
    }
  }}


  /* Department
 *
 * Stores the information associated with a Department at the university
 */
class Department implements Comparable<Department>
{
  String name;                /* name of this department */
  Double priority;            /* total money spent on this department */
  Queue<Item> itemsDesired;   /* list of items this department wants */
  Queue<Item> itemsReceived;  /* list of items this department received */
  Queue<Item> itemsRemoved;   /* list of items that were skipped because they exceeded the remaining budget */

  /*
   * Constructor to build a Department from the information in the given fileName
   */
  public Department( String fileName ){
    File file = new File(fileName);
    Scanner scnr;
    try{
      scnr = new Scanner(file);
    }catch(Exception e){
      e.printStackTrace();
      System.out.println("The file "+ fileName + " was not found.");
      return;
    }
    this.name = scnr.next();
    this.priority = 0.0;
    this.itemsDesired = new LinkedList<>();
    this.itemsReceived = new LinkedList<>();
    this.itemsRemoved = new LinkedList<>();

    while(scnr.hasNext()){
      String itemName = scnr.next();
      Double price = scnr.nextDouble();

      Item item = new Item(itemName, price);
      itemsDesired.add(item);

    }
    scnr.close();
    /* Open the fileName, create items based on the contents, and add those items to itemsDesired */

  }
    
  /*
   * Compares the data in the given Department to the data in this Department
   * Returns -1 if this Department comes first
   * Returns 0 if these Departments have equal priority
   * Returns 1 if the given Department comes first
   *
   * This function is to ensure the departments are sorted by the priority when put in the priority queue 
   */
  public int compareTo( Department dept ){
    return this.priority.compareTo( dept.priority );
  }

  public boolean equals( Department dept ){
    return this.name.compareTo( dept.name ) == 0;
  }

  @Override 
  @SuppressWarnings("unchecked") //Suppresses warning for cast
  public boolean equals(Object aThat) {
    if (this == aThat) //Shortcut the future comparisons if the locations in memory are the same
      return true;
    if (!(aThat instanceof Department))
      return false;
    Department that = (Department)aThat;
    return this.equals( that ); //Use above equals method
  }
  
  @Override
  public int hashCode() {
    return name.hashCode(); /* use the hashCode for data stored in this name */
  }

  /* Debugging tool
   * Converts this Department to a string
   */		
  public String toString() {
    return "NAME: " + name + "\nPRIORITY: " + priority + "\nDESIRED: " + itemsDesired + "\nRECEIVED " + itemsReceived + "\nREMOVED " + itemsRemoved + "\n";
  }
}

/* Item
 *
 * Stores the information associated with an Item which is desired by a Department
 */
class Item
{
  String name;    /* name of this item */
  Double price;   /* price of this item */

  /*
   * Constructor to build a Item
   */
  public Item( String name, Double price ){
    this.name = name;
    this.price = price;
  }

  /* Debugging tool
   * Converts this Item to a string
   */		
  public String toString() {
    return "{ " + name + ", " + price + " }";
  }
}
