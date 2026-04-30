package com.supplychain.service;

import com.supplychain.model.ProductEvent;
import com.supplychain.repository.ProductEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

@Service
public class BlockchainService {

    private final Web3j web3j;
    private final ProductEventRepository eventRepository;

    @Value("${blockchain.wallet.private-key}")
    private String privateKey;

    public BlockchainService(Web3j web3j, ProductEventRepository eventRepository) {
        this.web3j = web3j;
        this.eventRepository = eventRepository;
    }

    public void recordProductEvent(String productId, String action, String actor) throws Exception {
        Credentials credentials = Credentials.create(privateKey);

        String payload = String.format("{\"id\":\"%s\", \"action\":\"%s\", \"actor\":\"%s\"}", 
                        productId, action, actor);
        String hexData = Numeric.toHexString(payload.getBytes(StandardCharsets.UTF_8));

        EthGetTransactionCount ethGetTransactionCount = web3j.ethGetTransactionCount(
                credentials.getAddress(), DefaultBlockParameterName.LATEST).send();
        
        BigInteger nonce = ethGetTransactionCount.getTransactionCount();
        BigInteger gasPrice = web3j.ethGasPrice().send().getGasPrice();
        BigInteger gasLimit = BigInteger.valueOf(200000); // Increased gas limit for safety

        RawTransaction rawTransaction = RawTransaction.createTransaction(
                nonce, gasPrice, gasLimit, credentials.getAddress(), BigInteger.ZERO, hexData);

        byte[] signedMessage = TransactionEncoder.signMessage(rawTransaction, credentials);
        String hexValue = Numeric.toHexString(signedMessage);

        EthSendTransaction ethSendTx = web3j.ethSendRawTransaction(hexValue).send();

        if (ethSendTx.hasError()) {
            throw new RuntimeException("Blockchain Error: " + ethSendTx.getError().getMessage());
        }

        ProductEvent event = new ProductEvent(productId, action, actor, ethSendTx.getTransactionHash());
        eventRepository.save(event);
    }
}