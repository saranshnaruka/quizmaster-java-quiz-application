import java.sql.*;

public class SetupDB {
    public static void main(String[] args) {
        String url = "jdbc:sqlite:quiz.db";
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {

            // ── Create Tables ─────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL)"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS questions (" +
                "question_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "subject TEXT NOT NULL," +
                "question_text TEXT NOT NULL," +
                "option1 TEXT NOT NULL," +
                "option2 TEXT NOT NULL," +
                "option3 TEXT NOT NULL," +
                "option4 TEXT NOT NULL," +
                "correct_option INTEGER NOT NULL)"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS results (" +
                "result_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "subject TEXT NOT NULL," +
                "score INTEGER NOT NULL," +
                "total_questions INTEGER NOT NULL," +
                "date_taken TEXT NOT NULL)"
            );

            // Clear old questions to avoid duplicates
            stmt.execute("DELETE FROM questions");

            // ── DSA Questions ─────────────────────────────────────────────
            String[] dsa = {
                "('DSA','What is the time complexity of Binary Search?','O(n)','O(log n)','O(n^2)','O(1)',2)",
                "('DSA','Which data structure follows LIFO order?','Queue','Stack','Array','LinkedList',2)",
                "('DSA','What is the worst case time complexity of QuickSort?','O(n log n)','O(n)','O(n^2)','O(log n)',3)",
                "('DSA','Which tree traversal visits the root node first?','Inorder','Postorder','Preorder','Level Order',3)",
                "('DSA','What is the time complexity of inserting at the beginning of a LinkedList?','O(n)','O(log n)','O(1)','O(n^2)',3)",
                "('DSA','Which data structure is used to implement recursion?','Queue','Stack','Array','Graph',2)",
                "('DSA','What is the maximum number of nodes at level k of a binary tree?','k','2k','2^k','k^2',3)",
                "('DSA','Which sorting algorithm has the best average case complexity?','Bubble Sort','Insertion Sort','Merge Sort','Selection Sort',3)",
                "('DSA','What is a Graph with no cycles called?','Tree','DAG','Forest','Acyclic Graph',1)",
                "('DSA','Which data structure uses FIFO order?','Stack','Queue','Heap','Tree',2)",
                "('DSA','What is the space complexity of Merge Sort?','O(1)','O(log n)','O(n)','O(n^2)',3)",
                "('DSA','In a min-heap, the root element is always?','Maximum','Minimum','Average','Median',2)",
                "('DSA','Which algorithm is used to find shortest path in a graph?','DFS','BFS','Dijkstra','Prim',3)",
                "('DSA','What is the height of a balanced binary tree with n nodes?','O(n)','O(log n)','O(n^2)','O(1)',2)",
                "('DSA','Which data structure is best for implementing a priority queue?','Array','LinkedList','Heap','Stack',3)"
            };
            for (String q : dsa)
                stmt.execute("INSERT INTO questions (subject,question_text,option1,option2,option3,option4,correct_option) VALUES " + q);

            // ── OOP Questions ─────────────────────────────────────────────
            String[] oop = {
                "('OOP','Which concept binds data and functions together?','Polymorphism','Encapsulation','Inheritance','Abstraction',2)",
                "('OOP','Which keyword is used for inheritance in Java?','implements','this','extends','super',3)",
                "('OOP','What is method overloading?','Same name, different parameters','Same name, same parameters','Different name, same parameters','None of these',1)",
                "('OOP','An abstract class can be instantiated directly?','True','False','Depends on JVM','Only in interfaces',2)",
                "('OOP','Which of these supports multiple inheritance in Java?','Class','Abstract Class','Interface','Constructor',3)",
                "('OOP','What does the super keyword refer to?','Current object','Parent class','Child class','Static method',2)",
                "('OOP','Which access modifier makes a member accessible only within its class?','public','protected','default','private',4)",
                "('OOP','What is a constructor?','A method that returns a value','A method called automatically at object creation','A static method','An abstract method',2)",
                "('OOP','Which OOP principle hides internal implementation details?','Inheritance','Polymorphism','Abstraction','Encapsulation',3)",
                "('OOP','What is runtime polymorphism achieved through?','Method Overloading','Method Overriding','Interfaces','Constructors',2)",
                "('OOP','Which keyword prevents a method from being overridden?','static','final','abstract','private',2)",
                "('OOP','What is the default value of an object reference in Java?','0','empty','null','undefined',3)",
                "('OOP','Which method is called when an object is garbage collected?','delete()','finalize()','destroy()','remove()',2)",
                "('OOP','What is an interface in Java?','A class with only static methods','A blueprint with abstract methods','A type of constructor','A final class',2)",
                "('OOP','Which of these is not a pillar of OOP?','Encapsulation','Compilation','Inheritance','Polymorphism',2)"
            };
            for (String q : oop)
                stmt.execute("INSERT INTO questions (subject,question_text,option1,option2,option3,option4,correct_option) VALUES " + q);

            // ── DBMS Questions ────────────────────────────────────────────
            String[] dbms = {
                "('DBMS','What does DBMS stand for?','Data Backup Management System','Database Management System','Data Binary Management System','Database Monitoring System',2)",
                "('DBMS','Which key uniquely identifies each record in a table?','Foreign Key','Candidate Key','Primary Key','Super Key',3)",
                "('DBMS','What is a foreign key?','Key that is unique in a table','Key that references primary key of another table','Key with no duplicates','Key used for indexing',2)",
                "('DBMS','Which SQL command is used to retrieve data?','INSERT','UPDATE','SELECT','DELETE',3)",
                "('DBMS','What is normalization?','Adding redundancy','Removing redundancy to reduce anomalies','Creating indexes','Backing up data',2)",
                "('DBMS','Which normal form removes partial dependencies?','1NF','2NF','3NF','BCNF',2)",
                "('DBMS','What is a transaction in DBMS?','A query','A unit of work that is atomic','A table join','A stored procedure',2)",
                "('DBMS','ACID stands for?','Atomic Consistent Isolated Durable','Array Consistent Integer Durable','Atomic Complete Isolated Done','None',1)",
                "('DBMS','Which join returns all records from both tables?','INNER JOIN','LEFT JOIN','RIGHT JOIN','FULL OUTER JOIN',4)",
                "('DBMS','What is a view in SQL?','A physical table','A virtual table based on a query','An index','A stored procedure',2)",
                "('DBMS','Which SQL clause is used to filter groups?','WHERE','HAVING','GROUP BY','ORDER BY',2)",
                "('DBMS','What is an ER diagram used for?','Writing queries','Modeling database structure','Optimizing indexes','Backup planning',2)",
                "('DBMS','Which command removes all rows from a table without deleting structure?','DROP','DELETE','TRUNCATE','REMOVE',3)",
                "('DBMS','What does DDL stand for?','Data Definition Language','Data Display Language','Database Design Logic','None',1)",
                "('DBMS','Which isolation level prevents dirty reads?','Read Uncommitted','Read Committed','Repeatable Read','Serializable',2)"
            };
            for (String q : dbms)
                stmt.execute("INSERT INTO questions (subject,question_text,option1,option2,option3,option4,correct_option) VALUES " + q);

            // ── CN (Computer Networks) Questions ──────────────────────────
            String[] cn = {
                "('CN','What does OSI stand for?','Open System Interconnection','Open Source Interface','Optical Signal Interface','None',1)",
                "('CN','How many layers does the OSI model have?','4','5','6','7',4)",
                "('CN','Which layer is responsible for routing?','Transport','Network','Data Link','Application',2)",
                "('CN','What does IP stand for?','Internet Protocol','Internal Process','Interface Protocol','None',1)",
                "('CN','Which protocol is used for sending emails?','FTP','HTTP','SMTP','SNMP',3)",
                "('CN','What is the size of an IPv4 address?','16 bits','32 bits','64 bits','128 bits',2)",
                "('CN','Which layer handles end-to-end communication?','Network','Physical','Transport','Session',4)",
                "('CN','What does DNS stand for?','Domain Name System','Data Network Service','Dynamic Name Server','None',1)",
                "('CN','Which protocol is connectionless?','TCP','FTP','UDP','HTTP',3)",
                "('CN','What is the full form of HTTP?','HyperText Transfer Protocol','High Tech Transfer Protocol','HyperText Transmission Process','None',1)",
                "('CN','Which device connects different networks together?','Switch','Hub','Router','Bridge',3)",
                "('CN','What is the purpose of ARP?','Maps IP to MAC address','Maps MAC to IP address','Assigns IP addresses','Routes packets',1)",
                "('CN','Which topology has all devices connected to a central hub?','Ring','Mesh','Bus','Star',4)",
                "('CN','What is the size of an IPv6 address?','32 bits','64 bits','128 bits','256 bits',3)",
                "('CN','Which layer is responsible for encryption and decryption?','Application','Presentation','Session','Transport',2)"
            };
            for (String q : cn)
                stmt.execute("INSERT INTO questions (subject,question_text,option1,option2,option3,option4,correct_option) VALUES " + q);

            // ── OS (Operating Systems) Questions ──────────────────────────
            String[] os = {
                "('OS','What is an Operating System?','A programming language','Software that manages hardware and software resources','A hardware component','A type of network',2)",
                "('OS','Which scheduling algorithm gives minimum average waiting time?','FCFS','SJF','Round Robin','Priority',2)",
                "('OS','What is a deadlock?','A type of sorting','Situation where processes wait forever for resources','Memory overflow','CPU overload',2)",
                "('OS','Which of these is NOT a condition for deadlock?','Mutual Exclusion','Preemption','Hold and Wait','Circular Wait',2)",
                "('OS','What is virtual memory?','RAM extension using disk space','A type of cache','ROM memory','GPU memory',1)",
                "('OS','What does PCB stand for in OS?','Process Control Block','Program Counter Base','Processor Core Block','None',1)",
                "('OS','Which page replacement algorithm has least page faults optimally?','FIFO','LRU','Optimal','MRU',3)",
                "('OS','What is thrashing?','High CPU utilization','Excessive paging causing low CPU utilization','Memory leak','Cache miss',2)",
                "('OS','Which system call is used to create a process in Unix?','exec()','fork()','spawn()','create()',2)",
                "('OS','What is a semaphore used for?','Memory management','Process synchronization','File management','CPU scheduling',2)",
                "('OS','Which memory allocation strategy avoids external fragmentation?','Paging','Segmentation','Contiguous Allocation','None',1)",
                "('OS','What is the critical section problem?','CPU scheduling','Ensuring only one process in critical section at a time','Memory allocation','Deadlock avoidance',2)",
                "('OS','What does FIFO stand for?','First In First Out','Fast Input Fast Output','First Input Final Output','None',1)",
                "('OS','Which of these is a real-time operating system?','Windows 10','Ubuntu','VxWorks','macOS',3)",
                "('OS','What is a context switch?','Switching between users','Saving and restoring state of a process','Changing memory size','None',2)"
            };
            for (String q : os)
                stmt.execute("INSERT INTO questions (subject,question_text,option1,option2,option3,option4,correct_option) VALUES " + q);

            // ── Math Questions ────────────────────────────────────────────
            String[] math = {
                "('Math','What is the derivative of sin(x)?','cos(x)','-cos(x)','-sin(x)','tan(x)',1)",
                "('Math','What is the value of log(1)?','1','0','undefined','-1',2)",
                "('Math','What is the sum of interior angles of a triangle?','90','180','270','360',2)",
                "('Math','What is the value of 0! (zero factorial)?','0','1','undefined','infinity',2)",
                "('Math','Which of these is a prime number?','15','21','37','49',3)",
                "('Math','What is the integral of 1/x?','x','log(x)','1/x^2','e^x',2)",
                "('Math','What is the Pythagorean theorem?','a+b=c','a^2+b^2=c^2','a*b=c^2','a^2-b^2=c',2)",
                "('Math','What is the value of e (Euler number) approximately?','1.618','2.718','3.141','1.414',2)",
                "('Math','What is the rank of a matrix with all zero rows?','0','1','undefined','depends on columns',1)",
                "('Math','Which of these is NOT a type of matrix?','Square','Diagonal','Circular','Identity',3)",
                "('Math','What is the determinant of an identity matrix?','0','1','-1','infinity',2)",
                "('Math','What does P(A union B) equal?','P(A)+P(B)','P(A)+P(B)-P(A intersection B)','P(A)*P(B)','P(A)-P(B)',2)",
                "('Math','What is the mean of 2, 4, 6, 8, 10?','5','6','7','8',2)",
                "('Math','What is the derivative of x^n?','x^(n-1)','n*x^(n-1)','n*x^n','x^(n+1)',2)",
                "('Math','What is the value of sin(90 degrees)?','0','0.5','1','undefined',3)"
            };
            for (String q : math)
                stmt.execute("INSERT INTO questions (subject,question_text,option1,option2,option3,option4,correct_option) VALUES " + q);

            System.out.println("Database setup complete! All tables created.");
            System.out.println("Questions added: DSA(15) OOP(15) DBMS(15) CN(15) OS(15) Math(15) = 90 total.");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
