import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KnowledgeBase {

    // Represents one frequently asked question.
    public static class FAQ {
        private final String question;
        private final List<String> keywords;
        private final String answer;

        public FAQ(String question, List<String> keywords, String answer) {
            this.question = question;
            this.keywords = keywords;
            this.answer = answer;
        }

        public String getQuestion() {
            return question;
        }

        public List<String> getKeywords() {
            return keywords;
        }

        public String getAnswer() {
            return answer;
        }
    }

    // The list makes it easy to add, remove, or edit FAQs.
    private final List<FAQ> faqs = new ArrayList<>();

    public KnowledgeBase() {
        loadFAQs();
    }

    // Add or edit college questions and answers in this method.
    // Note: when two FAQs score the same, the one listed first wins.
    private void loadFAQs() {

        // Placed before "Admissions" so "documents for admission"
        // (a tie) gives the documents answer.
        faqs.add(new FAQ(
            "Admission documents",
            Arrays.asList("document", "documents", "required", "papers"),
            "Admission documents: Commonly required documents include "
            + "previous examination marksheets, identity proof, photographs, "
            + "and applicable certificates. Confirm the final list with "
            + "the admission office."
        ));

        faqs.add(new FAQ(
            "Admissions",
            Arrays.asList("admission", "apply", "application",
                          "enroll", "enrollment", "join", "eligibility"),
            "Admissions: Students can apply through the college admission "
            + "office or the official admission portal. Please check the "
            + "latest eligibility criteria and deadlines with the college."
        ));

        faqs.add(new FAQ(
            "Courses",
            Arrays.asList("course", "program", "branch", "degree",
                          "engineering", "subject", "study"),
            "Courses: This sample college offers undergraduate and "
            + "postgraduate programs in selected fields. Please check "
            + "the college prospectus for the actual courses and branches."
        ));

        faqs.add(new FAQ(
            "Fees",
            Arrays.asList("fee", "fees", "tuition", "payment",
                          "cost", "amount", "charges"),
            "Fees: The fee amount depends on the course and admission "
            + "category. Contact the accounts office for the current fee "
            + "structure and payment deadlines."
        ));

        faqs.add(new FAQ(
            "Scholarships",
            Arrays.asList("scholarship", "financial", "aid", "concession",
                          "government", "freeship", "grant"),
            "Scholarships: Eligible students may be able to apply for "
            + "government or institutional scholarships. Check the "
            + "scholarship portal and ask the college scholarship office "
            + "about eligibility and deadlines."
        ));

        faqs.add(new FAQ(
            "College timings",
            Arrays.asList("timing", "time", "schedule", "hours",
                          "open", "close", "lecture", "class"),
            "College timings: Class schedules may differ by course and "
            + "semester. Please check your department timetable or contact "
            + "the college office for the current schedule."
        ));

        faqs.add(new FAQ(
            "Hostel",
            Arrays.asList("hostel", "accommodation", "room", "residence",
                          "stay", "dormitory", "living"),
            "Hostel: Please contact the hostel administration to check "
            + "availability, room facilities, fees, and application "
            + "procedures. Availability may vary each academic year."
        ));

        faqs.add(new FAQ(
            "Examinations",
            Arrays.asList("exam", "examination", "test", "paper",
                          "assessment", "semester", "internal"),
            "Examinations: Internal and semester examination details "
            + "are usually announced by the department or examination "
            + "cell. Check the official timetable and notices regularly."
        ));

        faqs.add(new FAQ(
            "Results",
            Arrays.asList("result", "marks", "grade", "score",
                          "pass", "fail", "marksheet"),
            "Results: Check the official student portal or university "
            + "website for published results. If your result is missing "
            + "or incorrect, contact the examination cell."
        ));

        faqs.add(new FAQ(
            "Placements",
            Arrays.asList("placement", "job", "recruitment", "company",
                          "career", "employment", "hiring"),
            "Placements: The placement cell helps students learn about "
            + "recruitment drives, eligibility, and career opportunities. "
            + "Contact the placement office for the latest company visits "
            + "and placement statistics."
        ));

        faqs.add(new FAQ(
            "Internships",
            Arrays.asList("internship", "intern", "training", "industry",
                          "experience", "project"),
            "Internships: Students can explore internships through the "
            + "placement cell, college notices, and verified company "
            + "opportunities. Check any internship's requirements before "
            + "applying."
        ));

        faqs.add(new FAQ(
            "Library",
            Arrays.asList("library", "book", "books", "reading",
                          "borrow", "return", "journal"),
            "Library: The college library provides study resources and "
            + "may offer book borrowing facilities. Ask the librarian "
            + "about membership, borrowing limits, and opening hours."
        ));

        faqs.add(new FAQ(
            "Attendance",
            Arrays.asList("attendance", "absent", "present", "minimum",
                          "percentage", "shortage", "lectures"),
            "Attendance: Attendance requirements depend on college and "
            + "university rules. Check your department's attendance policy "
            + "and contact your class coordinator if you have a shortage."
        ));

        faqs.add(new FAQ(
            "Transport",
            Arrays.asList("transport", "bus", "travel", "commute",
                          "route", "pickup", "vehicle"),
            "Transport: Contact the college transport office to check "
            + "available bus routes, stops, fees, and timings."
        ));

        faqs.add(new FAQ(
            "Events",
            Arrays.asList("event", "fest", "festival", "competition",
                          "club", "activity", "cultural"),
            "Events: College events, festivals, and student activities "
            + "are generally announced through official notices and "
            + "student clubs. Check campus announcements for upcoming events."
        ));

        faqs.add(new FAQ(
            "Contact details",
            Arrays.asList("contact", "phone", "number", "email",
                          "address", "location", "office", "reach"),
            "Contact: Please use the contact details published on your "
            + "college's official website. The college office can direct "
            + "you to the relevant department."
        ));

        faqs.add(new FAQ(
            "Faculty",
            Arrays.asList("faculty", "teacher", "professor", "lecturer",
                          "staff", "hod", "department"),
            "Faculty: For faculty details, office hours, or department "
            + "queries, check your department's official page or contact "
            + "the department office."
        ));

        faqs.add(new FAQ(
            "Certificates",
            Arrays.asList("certificate", "transcript", "bonafide",
                          "leaving", "transfer", "document", "duplicate"),
            "Certificates: Contact the college administrative office "
            + "to request certificates, transcripts, or duplicate documents. "
            + "Ask about the application form, required documents, and fees."
        ));

        faqs.add(new FAQ(
            "Fees payment",
            Arrays.asList("pay", "payment", "installment", "installments",
                          "online", "receipt", "due"),
            "Fee payment: Ask the accounts office which payment methods "
            + "are accepted and whether installments are available. "
            + "Keep your payment receipt for future reference."
        ));
    }

    public List<FAQ> getFAQs() {
        return new ArrayList<>(faqs);
    }
}