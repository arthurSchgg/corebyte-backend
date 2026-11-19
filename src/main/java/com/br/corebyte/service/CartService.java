package com.br.corebyte.service;

import com.br.corebyte.dto.cart.AddCartItemRequestDTO;
import com.br.corebyte.dto.cart.CartResponseDTO;
import com.br.corebyte.dto.cart.UpdateCartItemRequestDTO;
import com.br.corebyte.entity.Cart;
import com.br.corebyte.entity.CartItem;
import com.br.corebyte.entity.Product;
import com.br.corebyte.entity.User;
import com.br.corebyte.exception.cartException.CartItemNotFoundException;
import com.br.corebyte.exception.cartException.CartNotFoundException;
import com.br.corebyte.exception.cartException.InsufficientStockException;
import com.br.corebyte.exception.cartException.InvalidCartQuantityException;
import com.br.corebyte.exception.productException.ProductNotFoundException;
import com.br.corebyte.exception.userException.UserNotFoundException;
import com.br.corebyte.mapper.CartMapper;
import com.br.corebyte.repository.CartRepository;
import com.br.corebyte.repository.ProductRepository;
import com.br.corebyte.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartMapper mapper;

    public CartService(CartRepository cartRepository, UserRepository userRepository, ProductRepository productRepository, CartMapper mapper) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.mapper = mapper;
    }

    @Transactional
    public CartResponseDTO addItem(UUID userId, AddCartItemRequestDTO requestDTO) {

        User user = userRepository.findActiveByIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        Cart cart = cartRepository.findByUserIdForUpdate(userId)
                .orElse(null);

        Product product = productRepository
                .findByIdForUpdate(requestDTO.productId())
                .orElseThrow(
                        () -> new ProductNotFoundException(
                                requestDTO.productId()
                        )
                );

        CartItem existingItem = null;

        if (cart != null) {
            existingItem = cart.getItems()
                    .stream()
                    .filter(item -> item.getProduct().getId()
                            .equals(product.getId()))
                    .findFirst()
                    .orElse(null);
        }

        int currentQuantity = existingItem == null ? 0 : existingItem.getQuantity();

        if (requestDTO.quantity() >
                Integer.MAX_VALUE - currentQuantity) {
            throw new InvalidCartQuantityException();
        }

        int newQuantity = currentQuantity + requestDTO.quantity();

        if (newQuantity > product.getStock()) {
            throw new InsufficientStockException(
                    product.getName(),
                    product.getStock(),
                    newQuantity
            );
        }

        if (cart == null) {
            cart = new Cart();
            cart.setUser(user);
        }

        if (existingItem != null) {
            existingItem.setQuantity(newQuantity);
        } else {
            CartItem newItem = new CartItem();

            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(requestDTO.quantity());

            cart.getItems().add(newItem);
        }

        Cart savedCart = cartRepository.save(cart);

        return mapper.toResponseDTO(savedCart);
    }

    @Transactional(readOnly = true)
    public CartResponseDTO getCart(UUID userId) {
        return mapper.toResponseDTO(findCartByUserId(userId));
    }

    private Cart findCartForUpdate(UUID userId) {

        userRepository.findActiveByIdForUpdate(userId)
                .orElseThrow(
                        () -> new UserNotFoundException(userId)
                );

        return cartRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(
                        () -> new CartNotFoundException(userId)
                );
    }

    @Transactional
    public CartResponseDTO updateItemQuantity(
            UUID userId,
            UUID itemId,
            UpdateCartItemRequestDTO requestDTO) {

        Cart cart = findCartForUpdate(userId);

        CartItem item = cart.getItems()
                .stream()
                .filter(cartItem -> cartItem.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(itemId));

        Product product = item.getProduct();

        if (requestDTO.quantity() > product.getStock()) {
            throw new InsufficientStockException(
                    product.getName(),
                    product.getStock(),
                    requestDTO.quantity()
            );
        }

        item.setQuantity(requestDTO.quantity());

        Cart savedCart = cartRepository.save(cart);

        return mapper.toResponseDTO(savedCart);
    }


    @Transactional
    public void removeItem(UUID userId, UUID itemId) {
        Cart cart = findCartForUpdate(userId);

        CartItem item = cart.getItems()
                .stream()
                .filter(cartItem -> cartItem.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(itemId));

        cart.getItems().remove(item);

        cartRepository.save(cart);
    }

    private Cart findCartByUserId(UUID userId) {
        if (userRepository.findByIdAndActiveTrue(userId).isEmpty()) {
            throw new UserNotFoundException(userId);
        }

        return cartRepository.findByUser_id(userId)
                .orElseThrow(() -> new CartNotFoundException(userId));
    }
}
