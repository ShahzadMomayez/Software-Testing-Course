package mizdooni.model;

public class Address {
    private String country;
    private String city;
    private String street;

    public Address(String country, String city, String street) {
        this.country = country;
        this.city = city;
        this.street = street;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    @Override
    public boolean equals(Object o) {
        // Step 1: Check if the current instance is compared to itself
        if (this == o) return true;

        // Step 2: Check if the object is an instance of Person
        if (o == null || getClass() != o.getClass()) return false;

        // Step 3: Cast the object and compare fields
        Address address = (Address) o;
        return address.country.equals(country) && address.city.equals(city) && address.street.equals(street);
    }

}
