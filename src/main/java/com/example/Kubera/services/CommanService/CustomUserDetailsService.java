package com.example.Kubera.services.CommanService;

import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.Security.CustomUserDetails;
import com.example.Kubera.repositories.AgentRepository;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.JewellerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private JewellerRepository jewellerRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // First check in Agent Repository
        AgentInfo agent = agentRepository.findByUsername(username).orElse(null);
        if (agent != null) {
            return new CustomUserDetails(agent.getUsername(), agent.getPassword(), "ROLE_AGENT");
        }

        // Second check in Jeweller Repository
        JewellersInfo jeweller = jewellerRepository.findByUsername(username).orElse(null);
        if (jeweller != null) {
            return new CustomUserDetails(jeweller.getUsername(), jeweller.getPassword(), "ROLE_JEWELLER");
        }

        // Finally, check in Artist Repository
        ArtistInfo artist = artistRepository.findByUsername(username).orElse(null);
        if (artist != null) {
            return new CustomUserDetails(artist.getUsername(), artist.getPassword(), "ROLE_ARTIST");
        }

        throw new UsernameNotFoundException("User with username: " + username + " not found");
    }
}