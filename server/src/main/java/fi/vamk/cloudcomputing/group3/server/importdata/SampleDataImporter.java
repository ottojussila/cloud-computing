package fi.vamk.cloudcomputing.group3.server.importdata;

import fi.vamk.cloudcomputing.group3.server.entity.Customer;
import fi.vamk.cloudcomputing.group3.server.entity.Laptop;
import fi.vamk.cloudcomputing.group3.server.entity.SupportAgreement;
import fi.vamk.cloudcomputing.group3.server.entity.SupportGuide;
import fi.vamk.cloudcomputing.group3.server.entity.SupportTicket;
import fi.vamk.cloudcomputing.group3.server.repository.CustomerRepository;
import fi.vamk.cloudcomputing.group3.server.repository.LaptopRepository;
import fi.vamk.cloudcomputing.group3.server.repository.SupportAgreementRepository;
import fi.vamk.cloudcomputing.group3.server.repository.SupportGuideRepository;
import fi.vamk.cloudcomputing.group3.server.repository.SupportTicketRepository;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

@Component
public class SampleDataImporter implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final LaptopRepository laptopRepository;
    private final SupportAgreementRepository agreementRepository;
    private final SupportTicketRepository ticketRepository;
    private final SupportGuideRepository guideRepository;

    public SampleDataImporter(
            CustomerRepository customerRepository,
            LaptopRepository laptopRepository,
            SupportAgreementRepository agreementRepository,
            SupportTicketRepository ticketRepository,
            SupportGuideRepository guideRepository) {
        this.customerRepository = customerRepository;
        this.laptopRepository = laptopRepository;
        this.agreementRepository = agreementRepository;
        this.ticketRepository = ticketRepository;
        this.guideRepository = guideRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (customerRepository.count() > 0) {
            return;
        }
        importCustomers("sample-data/data/customers.csv");
        importLaptops("sample-data/data/laptops.csv");
        importAgreements("sample-data/data/agreement-index.csv");
        importTickets("sample-data/data/support-tickets.json");
        importGuides();
        System.out.println("Company Brain sample data seeded into PostgreSQL.");
    }

    private void importCustomers(String path) throws IOException {
        for (List<String> row : readCsvRows(path)) {
            Customer c = new Customer();
            c.setCustomerId(row.get(0));
            c.setOrganisationName(row.get(1));
            c.setSupportEmail(row.get(2));
            c.setSite(row.get(3));
            customerRepository.save(c);
        }
    }

    private void importLaptops(String path) throws IOException {
        for (List<String> row : readCsvRows(path)) {
            Laptop l = new Laptop();
            l.setDeviceId(row.get(0));
            l.setCustomerId(row.get(1));
            l.setManufacturer(row.get(2));
            l.setModel(row.get(3));
            l.setSerialNumber(row.get(4));
            l.setOperatingSystem(row.get(5));
            l.setSite(row.get(6));
            l.setStatus(row.get(7));
            laptopRepository.save(l);
        }
    }

    private void importAgreements(String path) throws IOException {
        for (List<String> row : readCsvRows(path)) {
            SupportAgreement a = new SupportAgreement();
            a.setAgreementId(row.get(0));
            a.setCustomerId(row.get(1));
            a.setTitle(row.get(2));
            a.setSupportPlan(row.get(3));
            a.setValidFrom(LocalDate.parse(row.get(4)));
            a.setValidUntil(LocalDate.parse(row.get(5)));
            a.setPdfPath(row.get(6));
            try (InputStream in = new ClassPathResource("sample-data/" + row.get(6)).getInputStream()) {
                a.setPdfData(in.readAllBytes());
            }
            agreementRepository.save(a);
        }
    }

    private void importTickets(String path) throws IOException {
        String json = readClasspathString(path);
        for (JsonRow row : parseSimpleJsonArray(json)) {
            Map<String, String> obj = row.fields();
            SupportTicket t = new SupportTicket();
            t.setTicketId(obj.get("ticket_id"));
            t.setCustomerId(obj.get("customer_id"));
            t.setDeviceId(obj.get("device_id"));
            t.setOpenedAt(OffsetDateTime.parse(obj.get("opened_at")));
            t.setTitle(obj.get("title"));
            t.setDescription(obj.get("description"));
            t.setStatus(obj.get("status"));
            t.setResolution(obj.get("resolution"));
            ticketRepository.save(t);
        }
    }

    private void importGuides() throws IOException {
        Map<String, String> folderToStatus = Map.of(
                "current", "current",
                "archive", "archive",
                "drafts", "draft"
        );
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        for (Map.Entry<String, String> entry : folderToStatus.entrySet()) {
            Resource[] resources = resolver.getResources("classpath:sample-data/guides/" + entry.getKey() + "/*.md");
            for (Resource res : resources) {
                String filename = res.getFilename();
                if (filename == null) continue;
                String baseName = filename.replaceFirst("\\.md$", "");
                String content;
                try (InputStream in = res.getInputStream()) {
                    content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }

                String version = "v1";
                String guideId = baseName;
                Matcher m = Pattern.compile("^(.*)-(v\\d+)$").matcher(baseName);
                if (m.matches()) {
                    guideId = m.group(1);
                    version = m.group(2);
                }
                String title = content.lines()
                        .filter(line -> line.startsWith("# "))
                        .map(line -> line.substring(2).trim())
                        .findFirst()
                        .orElse(baseName);

                SupportGuide guide = new SupportGuide();
                guide.setGuideId(guideId);
                guide.setVersion(version);
                guide.setStatus(entry.getValue());
                guide.setSlug(entry.getKey() + "-" + baseName);
                guide.setTitle(title);
                guide.setMarkdownContent(content);
                guideRepository.save(guide);
            }
        }
    }

    private String readClasspathString(String path) throws IOException {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private List<List<String>> readCsvRows(String path) throws IOException {
        String content = readClasspathString(path);
        String[] lines = content.split("\\R");
        List<List<String>> rows = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            List<String> cols = new ArrayList<>();
            for (String cell : line.split(",", -1)) {
                cols.add(cell.trim());
            }
            rows.add(cols);
        }
        return rows;
    }

private record JsonRow(Map<String, String> fields) {}

    private List<JsonRow> parseSimpleJsonArray(String json) {
        List<JsonRow> result = new ArrayList<>();
        Matcher objMatcher = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL).matcher(json);
        Pattern fieldPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(null|\"((?:\\\\.|[^\"])*)\")");
        while (objMatcher.find()) {
            Map<String, String> map = new LinkedHashMap<>();
            Matcher fieldMatcher = fieldPattern.matcher(objMatcher.group(1));
            while (fieldMatcher.find()) {
                String key = fieldMatcher.group(1);
                String rawVal = fieldMatcher.group(2);
                if ("null".equals(rawVal)) {
                    map.put(key, null);
                } else {
                    map.put(key, fieldMatcher.group(3).replace("\\\"", "\"").replace("\\n", "\n"));
                }
            }
            if (!map.isEmpty()) {
                result.add(new JsonRow(map));
            }
        }
        return result;
    }
}