import java.io.Serializable;

class Zakaznik implements Serializable {
    String index, customerId, firstName, lastName, company, city, country, phone1, phone2, email, subDate, website;

    public Zakaznik(String[] d) {
        this.index = d[0];
        this.customerId = d[1];
        this.firstName = d[2];
        this.lastName = d[3];
        this.company = d[4].replace("\"", "");
        this.city = d[5];
        this.country = d[6];
        this.phone1 = d[7];
        this.phone2 = d[8];
        this.email = d[9];
        this.subDate = d[10];
        this.website = d[11];
    }

    @Override
    public String toString() {
        return index + " | " + firstName + " " + lastName + " | Firma: " + company +
                " | Město: " + city + " | Země: " + country + " | Email: " + email + " | Web: " + website;
    }
}