package servelesspoc.product.repository;

import jakarta.inject.Singleton;
import servelesspoc.product.model.Product;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class ProductRepository {

    private final DynamoDbTable<Product> productTable;

    public ProductRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient) {
        this.productTable = dynamoDbEnhancedClient.table(
                System.getenv("PRODUCTS_TABLE_NAME"),
                TableSchema.fromBean(Product.class)
        );
    }

    public Product save(Product product) {
        productTable.putItem(product);
        return product;
    }

    public Optional<Product> findById(String id) {
        Key key = Key.builder().partitionValue(id).build();
        Product product = productTable.getItem(key);
        return Optional.ofNullable(product);
    }

    public List<Product> findAll() {
        return productTable.scan(ScanEnhancedRequest.builder().build())
                .items()
                .stream()
                .collect(Collectors.toList());
    }

    public Product update(Product product) {
        return productTable.updateItem(product);
    }

    public void delete(String id) {
        Key key = Key.builder().partitionValue(id).build();
        productTable.deleteItem(key);
    }

    public boolean existsById(String id) {
        return findById(id).isPresent();
    }
}
