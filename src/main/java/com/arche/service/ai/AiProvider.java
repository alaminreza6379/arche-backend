package com.arche.service.ai;

import com.arche.entity.Message;
import com.arche.entity.User;
import java.util.List;

public interface AiProvider {
    AiResponse generate(User user, String prompt, List<Message> history);
}
