package tz.beka.config;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
@Configuration
public class StorageConfig {
 @Bean S3Client s3Client(@Value("${beka.storage.endpoint}") String endpoint,@Value("${beka.storage.region}") String region,@Value("${beka.storage.access-key}") String access,@Value("${beka.storage.secret-key}") String secret){
  if(!StringUtils.hasText(endpoint)||!StringUtils.hasText(access)||!StringUtils.hasText(secret)) return null;
  return S3Client.builder().endpointOverride(URI.create(endpoint)).region(Region.of(region)).credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(access,secret))).serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build()).build();
 }
}