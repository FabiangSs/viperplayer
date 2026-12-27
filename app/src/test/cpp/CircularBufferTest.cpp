#include "TestFramework.h"

#include "viper/utils/CircularBuffer.h"

#include <vector>

using viper::utils::CircularBuffer;

VIPER_TEST(circularBuffer_pushPopPreservesStereoOrder) {
    CircularBuffer buffer(2, 4); // 2 channels, 4 frames
    std::vector<float> input = {1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f}; // 3 frames
    CHECK(buffer.Push(input.data(), 3) == 3);

    std::vector<float> output(6, 0.0f);
    CHECK(buffer.Pop(output.data(), 3) == 3);
    for (size_t i = 0; i < input.size(); ++i) {
        CHECK(output[i] == input[i]);
    }
}

VIPER_TEST(circularBuffer_capacityLimitsPush) {
    CircularBuffer buffer(1, 2);
    std::vector<float> input = {1.0f, 2.0f, 3.0f};
    CHECK(buffer.Push(input.data(), 3) == 2);
    CHECK(buffer.GetSize() == 2);
    CHECK(buffer.Push(input.data(), 1) == 0);
}

VIPER_TEST(circularBuffer_peekDoesNotConsume) {
    CircularBuffer buffer(1, 4);
    std::vector<float> input = {7.0f, 8.0f};
    buffer.Push(input.data(), 2);
    std::vector<float> peeked(2, 0.0f);
    CHECK(buffer.Peek(peeked.data(), 2) == 2);
    CHECK(buffer.GetSize() == 2);
    CHECK(peeked[0] == 7.0f && peeked[1] == 8.0f);
}

VIPER_TEST(circularBuffer_resetClearsData) {
    CircularBuffer buffer(1, 4);
    std::vector<float> input = {1.0f, 2.0f};
    buffer.Push(input.data(), 2);
    buffer.Reset();
    CHECK(buffer.GetSize() == 0);
    std::vector<float> output(2, 9.0f);
    CHECK(buffer.Pop(output.data(), 2) == 0);
}