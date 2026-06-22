package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Wallet;
import com.citywallet.citywallet.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Transactional
@AllArgsConstructor
public class WalletService
{
    private final WalletRepository walletRepository;
    public void createWallet(AppUser user)
    {
        Wallet wallet = new Wallet();
        wallet.setAppUser(user);
        walletRepository.save(wallet);
    }
}
