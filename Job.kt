package com.example.jobportal.data

data class Job(
    val id: Int,
    val title: String,
    val company: String,
    val location: String,
    val salary: String,
    val type: String,
    val description: String,
    val requirements: List<String>,
    val postedDate: String,
    val category: String
)

object JobRepository {
    val jobs = listOf(
        Job(
            id = 1, title = "Senior Android Developer",
            company = "TechCorp Solutions", location = "Bengaluru, Karnataka",
            salary = "₹15-25 LPA", type = "Full-time",
            description = "We are looking for an experienced Android Developer to join our dynamic team and build cutting-edge mobile applications.",
            requirements = listOf("5+ years Android development", "Strong Kotlin & Java", "Experience with Jetpack libraries"),
            postedDate = "2 days ago", category = "Technology"
        ),
        Job(
            id = 2, title = "UI/UX Designer",
            company = "Creative Minds Studio", location = "Mumbai, Maharashtra",
            salary = "₹8-15 LPA", type = "Full-time",
            description = "Join our creative team as a UI/UX Designer. You will be responsible for creating beautiful and intuitive interfaces.",
            requirements = listOf("3+ years UI/UX design", "Proficiency in Figma, Adobe XD", "Portfolio required"),
            postedDate = "1 week ago", category = "Design"
        ),
        Job(
            id = 3, title = "Full Stack Developer",
            company = "StartUp Innovations", location = "Hyderabad, Telangana",
            salary = "₹12-20 LPA", type = "Full-time",
            description = "Build and maintain scalable web applications using modern frameworks.",
            requirements = listOf("4+ years full stack dev", "React.js and Node.js", "REST API design"),
            postedDate = "3 days ago", category = "Technology"
        ),
        Job(
            id = 4, title = "Data Analyst",
            company = "Analytics Hub", location = "Pune, Maharashtra",
            salary = "₹6-12 LPA", type = "Part-time",
            description = "Analyse large datasets to drive business decisions.",
            requirements = listOf("Python, SQL expertise", "Experience with Tableau", "Statistics background"),
            postedDate = "5 days ago", category = "Analytics"
        ),
        Job(
            id = 5, title = "DevOps Engineer",
            company = "CloudBase India", location = "Chennai, Tamil Nadu",
            salary = "₹18-28 LPA", type = "Full-time",
            description = "Manage CI/CD pipelines and cloud infrastructure.",
            requirements = listOf("AWS / GCP experience", "Docker & Kubernetes", "Scripting in Bash/Python"),
            postedDate = "1 day ago", category = "Technology"
        )
    )

    val categories = listOf("All", "Technology", "Design", "Analytics")

    fun getJobById(id: Int): Job? = jobs.find { it.id == id }

    fun searchJobs(query: String, category: String = "All"): List<Job> {
        var result = if (category == "All") jobs else jobs.filter { it.category == category }
        if (query.isNotEmpty()) {
            result = result.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.company.contains(query, ignoreCase = true) ||
                it.location.contains(query, ignoreCase = true)
            }
        }
        return result
    }

    fun sortBySalary(): List<Job> = jobs.sortedBy { it.salary }
}
