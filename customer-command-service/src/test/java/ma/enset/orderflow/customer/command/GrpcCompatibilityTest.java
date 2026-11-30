package ma.enset.orderflow.customer.command;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class GrpcCompatibilityTest {
  @Test
  void grpcMetadataUsesACompatibleGuavaVersion() {
    // Régression : Eureka apportait Guava 14 et faisait échouer ce code au démarrage Axon.
    assertNotNull(
        io.grpc.Metadata.Key.of("authorization", io.grpc.Metadata.ASCII_STRING_MARSHALLER));
  }
}
