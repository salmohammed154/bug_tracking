public class Project {
    //private for encapsulation
    private final int projectId; //id never changes
    private String name;
    private String description;
    //didn't add the description in the parameter list because it said its (optional)
    public Project(int projectId , String name) {
        this(projectId, name, "");
    }
    public Project(int projectId, String name,String description) {
        this.projectId = projectId;
        if(projectId<=0){
            //throw = raise an error
            //new IllegalArgumentException(...) = create an exception object
            //"Project ID must be positive." = error message
            throw new IllegalArgumentException("Project ID must be positive.");
        }
        setName(name);
        setDescription(description);
    }
    //setter and getters are methods used to access and modify private variables 
    //setter method used to access or modify private variables (setter write-only)
    public void setName(String name){
        if (name == null || name.isEmpty()) {
            //throw = raise an error
            //new IllegalArgumentException(...) = create an exception object
            //"Project ID must be positive." = error message
            throw new IllegalArgumentException("Project name cannot be empty.");
        }
        this.name = name.trim();
    }
    //setter method used to access or modify private variables (setter write-only)
    public void setDescription(String description){
        this.description = (description == null) ? "" : description;
    }
    //to use private variables outside the class we need getter(read)
    public int getProjectId(){
        return projectId;
    }
    //to use private variables outside the class we need getter
    public String getName(){
        return name;
    }
    //to use private variables outside the class we need getter
    public String getDescription(){
        return description;
    }
    //toString function from the class object 
    //it tells the java hoe to display an object as text
    @Override
    public String toString(){
        //how it is displayed eg:"[1] Bug Tracker"
        String text = "[" + projectId + "] " + name;
         //checks whether the description is empty 
         //if description is there eg:"[1] Bug Tracker - Tracks software bugs" else if its not there "[1] Bug Tracker"
        return description.isEmpty() ? text : text + " - " + description;
    }

}
