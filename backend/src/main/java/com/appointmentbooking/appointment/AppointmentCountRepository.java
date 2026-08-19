package com.appointmentbooking.appointment;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.query.Criteria.where;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AppointmentCountRepository {
  private final MongoTemplate mongo;

  AppointmentCountRepository(MongoTemplate mongo) { this.mongo = mongo; }

  public Map<String, Long> countByCustomerIds(Collection<String> customerIds) {
    if (customerIds.isEmpty()) return Map.of();
    var aggregation = newAggregation(match(where("customerId").in(customerIds)),
        group("customerId").count().as("count"));
    return mongo.aggregate(aggregation, Appointment.class, CustomerCount.class).getMappedResults().stream()
        .collect(Collectors.toMap(CustomerCount::customerId, CustomerCount::count));
  }

  record CustomerCount(@Id String customerId, long count) {}
}
