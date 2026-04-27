package cz.bp.vulkan;

import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkApplicationInfo;
import org.lwjgl.vulkan.VkAttachmentDescription;
import org.lwjgl.vulkan.VkAttachmentReference;
import org.lwjgl.vulkan.VkBufferCreateInfo;
import org.lwjgl.vulkan.VkClearValue;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkCommandBufferAllocateInfo;
import org.lwjgl.vulkan.VkCommandBufferBeginInfo;
import org.lwjgl.vulkan.VkCommandPoolCreateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkDeviceQueueCreateInfo;
import org.lwjgl.vulkan.VkExtent2D;
import org.lwjgl.vulkan.VkFenceCreateInfo;
import org.lwjgl.vulkan.VkFramebufferCreateInfo;
import org.lwjgl.vulkan.VkGraphicsPipelineCreateInfo;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkImageViewCreateInfo;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkInstanceCreateInfo;
import org.lwjgl.vulkan.VkMemoryAllocateInfo;
import org.lwjgl.vulkan.VkMemoryRequirements;
import org.lwjgl.vulkan.VkOffset2D;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPipelineColorBlendAttachmentState;
import org.lwjgl.vulkan.VkPipelineColorBlendStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineInputAssemblyStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineLayoutCreateInfo;
import org.lwjgl.vulkan.VkPipelineMultisampleStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineRasterizationStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineShaderStageCreateInfo;
import org.lwjgl.vulkan.VkPipelineVertexInputStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineViewportStateCreateInfo;
import org.lwjgl.vulkan.VkExtensionProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceMemoryProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import org.lwjgl.vulkan.VkPresentInfoKHR;
import org.lwjgl.vulkan.VkPushConstantRange;
import org.lwjgl.vulkan.VkQueue;
import org.lwjgl.vulkan.VkQueueFamilyProperties;
import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkRenderPassBeginInfo;
import org.lwjgl.vulkan.VkRenderPassCreateInfo;
import org.lwjgl.vulkan.VkSemaphoreCreateInfo;
import org.lwjgl.vulkan.VkShaderModuleCreateInfo;
import org.lwjgl.vulkan.VkSubmitInfo;
import org.lwjgl.vulkan.VkSubpassDependency;
import org.lwjgl.vulkan.VkSubpassDescription;
import org.lwjgl.vulkan.VkSurfaceCapabilitiesKHR;
import org.lwjgl.vulkan.VkSurfaceFormatKHR;
import org.lwjgl.vulkan.VkSwapchainCreateInfoKHR;
import org.lwjgl.vulkan.VkVertexInputAttributeDescription;
import org.lwjgl.vulkan.VkVertexInputBindingDescription;
import org.lwjgl.vulkan.VkViewport;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

import static org.lwjgl.glfw.GLFW.GLFW_CLIENT_API;
import static org.lwjgl.glfw.GLFW.GLFW_FALSE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;
import static org.lwjgl.glfw.GLFW.GLFW_NO_API;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.GLFW_RESIZABLE;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwDestroyWindow;
import static org.lwjgl.glfw.GLFW.glfwGetFramebufferSize;
import static org.lwjgl.glfw.GLFW.glfwGetKey;
import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwPollEvents;
import static org.lwjgl.glfw.GLFW.glfwSetWindowShouldClose;
import static org.lwjgl.glfw.GLFW.glfwShowWindow;
import static org.lwjgl.glfw.GLFW.glfwTerminate;
import static org.lwjgl.glfw.GLFW.glfwWaitEvents;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;
import static org.lwjgl.glfw.GLFW.glfwWindowShouldClose;
import static org.lwjgl.glfw.GLFWVulkan.glfwCreateWindowSurface;
import static org.lwjgl.glfw.GLFWVulkan.glfwGetRequiredInstanceExtensions;
import static org.lwjgl.glfw.GLFWVulkan.glfwVulkanSupported;
import static org.lwjgl.system.MemoryUtil.NULL;
import static org.lwjgl.system.MemoryUtil.memByteBuffer;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_compile_into_spv;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_compilation_status_success;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_compiler_initialize;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_compiler_release;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_glsl_fragment_shader;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_glsl_vertex_shader;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_result_get_bytes;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_result_get_compilation_status;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_result_get_error_message;
import static org.lwjgl.util.shaderc.Shaderc.shaderc_result_release;
import static org.lwjgl.vulkan.KHRSurface.VK_COLOR_SPACE_SRGB_NONLINEAR_KHR;
import static org.lwjgl.vulkan.KHRSurface.VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR;
import static org.lwjgl.vulkan.KHRSurface.VK_PRESENT_MODE_FIFO_KHR;
import static org.lwjgl.vulkan.KHRSurface.VK_PRESENT_MODE_IMMEDIATE_KHR;
import static org.lwjgl.vulkan.KHRSurface.VK_SURFACE_TRANSFORM_IDENTITY_BIT_KHR;
import static org.lwjgl.vulkan.KHRSurface.vkDestroySurfaceKHR;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfaceCapabilitiesKHR;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfacePresentModesKHR;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfaceSupportKHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_ERROR_OUT_OF_DATE_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_IMAGE_LAYOUT_PRESENT_SRC_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_KHR_SWAPCHAIN_EXTENSION_NAME;
import static org.lwjgl.vulkan.KHRSwapchain.VK_STRUCTURE_TYPE_SWAPCHAIN_CREATE_INFO_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_STRUCTURE_TYPE_PRESENT_INFO_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_SUBOPTIMAL_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkAcquireNextImageKHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkCreateSwapchainKHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkDestroySwapchainKHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkGetSwapchainImagesKHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkQueuePresentKHR;
import static org.lwjgl.vulkan.VK10.VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT;
import static org.lwjgl.vulkan.VK10.VK_API_VERSION_1_0;
import static org.lwjgl.vulkan.VK10.VK_ATTACHMENT_LOAD_OP_CLEAR;
import static org.lwjgl.vulkan.VK10.VK_ATTACHMENT_LOAD_OP_DONT_CARE;
import static org.lwjgl.vulkan.VK10.VK_ATTACHMENT_STORE_OP_DONT_CARE;
import static org.lwjgl.vulkan.VK10.VK_ATTACHMENT_STORE_OP_STORE;
import static org.lwjgl.vulkan.VK10.VK_BLEND_FACTOR_ONE;
import static org.lwjgl.vulkan.VK10.VK_BLEND_FACTOR_ZERO;
import static org.lwjgl.vulkan.VK10.VK_BLEND_OP_ADD;
import static org.lwjgl.vulkan.VK10.VK_BUFFER_USAGE_VERTEX_BUFFER_BIT;
import static org.lwjgl.vulkan.VK10.VK_COLOR_COMPONENT_A_BIT;
import static org.lwjgl.vulkan.VK10.VK_COLOR_COMPONENT_B_BIT;
import static org.lwjgl.vulkan.VK10.VK_COLOR_COMPONENT_G_BIT;
import static org.lwjgl.vulkan.VK10.VK_COLOR_COMPONENT_R_BIT;
import static org.lwjgl.vulkan.VK10.VK_COMMAND_BUFFER_LEVEL_PRIMARY;
import static org.lwjgl.vulkan.VK10.VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT;
import static org.lwjgl.vulkan.VK10.VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT;
import static org.lwjgl.vulkan.VK10.VK_CULL_MODE_NONE;
import static org.lwjgl.vulkan.VK10.VK_FALSE;
import static org.lwjgl.vulkan.VK10.VK_FENCE_CREATE_SIGNALED_BIT;
import static org.lwjgl.vulkan.VK10.VK_FORMAT_B8G8R8A8_SRGB;
import static org.lwjgl.vulkan.VK10.VK_FORMAT_R32G32_SFLOAT;
import static org.lwjgl.vulkan.VK10.VK_FRONT_FACE_COUNTER_CLOCKWISE;
import static org.lwjgl.vulkan.VK10.VK_IMAGE_ASPECT_COLOR_BIT;
import static org.lwjgl.vulkan.VK10.VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL;
import static org.lwjgl.vulkan.VK10.VK_IMAGE_LAYOUT_UNDEFINED;
import static org.lwjgl.vulkan.VK10.VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT;
import static org.lwjgl.vulkan.VK10.VK_IMAGE_VIEW_TYPE_2D;
import static org.lwjgl.vulkan.VK10.VK_LOGIC_OP_COPY;
import static org.lwjgl.vulkan.VK10.VK_MAKE_VERSION;
import static org.lwjgl.vulkan.VK10.VK_MEMORY_PROPERTY_HOST_COHERENT_BIT;
import static org.lwjgl.vulkan.VK10.VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT;
import static org.lwjgl.vulkan.VK10.VK_NULL_HANDLE;
import static org.lwjgl.vulkan.VK10.VK_PHYSICAL_DEVICE_TYPE_DISCRETE_GPU;
import static org.lwjgl.vulkan.VK10.VK_PIPELINE_BIND_POINT_GRAPHICS;
import static org.lwjgl.vulkan.VK10.VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT;
import static org.lwjgl.vulkan.VK10.VK_POLYGON_MODE_FILL;
import static org.lwjgl.vulkan.VK10.VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST;
import static org.lwjgl.vulkan.VK10.VK_QUEUE_GRAPHICS_BIT;
import static org.lwjgl.vulkan.VK10.VK_SAMPLE_COUNT_1_BIT;
import static org.lwjgl.vulkan.VK10.VK_SHARING_MODE_CONCURRENT;
import static org.lwjgl.vulkan.VK10.VK_SHARING_MODE_EXCLUSIVE;
import static org.lwjgl.vulkan.VK10.VK_SHADER_STAGE_FRAGMENT_BIT;
import static org.lwjgl.vulkan.VK10.VK_SHADER_STAGE_VERTEX_BIT;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_APPLICATION_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_BUFFER_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_DEVICE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_FENCE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_FRAMEBUFFER_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_GRAPHICS_PIPELINE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_COLOR_BLEND_STATE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_INPUT_ASSEMBLY_STATE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_LAYOUT_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_MULTISAMPLE_STATE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_RASTERIZATION_STATE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_VERTEX_INPUT_STATE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_VIEWPORT_STATE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_RENDER_PASS_BEGIN_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_RENDER_PASS_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_SHADER_MODULE_CREATE_INFO;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_SUBMIT_INFO;
import static org.lwjgl.vulkan.VK10.VK_SUBPASS_CONTENTS_INLINE;
import static org.lwjgl.vulkan.VK10.VK_SUBPASS_EXTERNAL;
import static org.lwjgl.vulkan.VK10.VK_SUCCESS;
import static org.lwjgl.vulkan.VK10.VK_VERTEX_INPUT_RATE_INSTANCE;
import static org.lwjgl.vulkan.VK10.VK_VERTEX_INPUT_RATE_VERTEX;
import static org.lwjgl.vulkan.VK10.vkAllocateCommandBuffers;
import static org.lwjgl.vulkan.VK10.vkAllocateMemory;
import static org.lwjgl.vulkan.VK10.vkBeginCommandBuffer;
import static org.lwjgl.vulkan.VK10.vkBindBufferMemory;
import static org.lwjgl.vulkan.VK10.vkCmdBeginRenderPass;
import static org.lwjgl.vulkan.VK10.vkCmdBindPipeline;
import static org.lwjgl.vulkan.VK10.vkCmdBindVertexBuffers;
import static org.lwjgl.vulkan.VK10.vkCmdDraw;
import static org.lwjgl.vulkan.VK10.vkCmdEndRenderPass;
import static org.lwjgl.vulkan.VK10.vkCmdPushConstants;
import static org.lwjgl.vulkan.VK10.vkCreateBuffer;
import static org.lwjgl.vulkan.VK10.vkCreateCommandPool;
import static org.lwjgl.vulkan.VK10.vkCreateDevice;
import static org.lwjgl.vulkan.VK10.vkCreateFence;
import static org.lwjgl.vulkan.VK10.vkCreateFramebuffer;
import static org.lwjgl.vulkan.VK10.vkCreateGraphicsPipelines;
import static org.lwjgl.vulkan.VK10.vkCreateImageView;
import static org.lwjgl.vulkan.VK10.vkCreateInstance;
import static org.lwjgl.vulkan.VK10.vkCreatePipelineLayout;
import static org.lwjgl.vulkan.VK10.vkCreateRenderPass;
import static org.lwjgl.vulkan.VK10.vkCreateSemaphore;
import static org.lwjgl.vulkan.VK10.vkCreateShaderModule;
import static org.lwjgl.vulkan.VK10.vkDestroyBuffer;
import static org.lwjgl.vulkan.VK10.vkDestroyCommandPool;
import static org.lwjgl.vulkan.VK10.vkDestroyDevice;
import static org.lwjgl.vulkan.VK10.vkDestroyFence;
import static org.lwjgl.vulkan.VK10.vkDestroyFramebuffer;
import static org.lwjgl.vulkan.VK10.vkDestroyImageView;
import static org.lwjgl.vulkan.VK10.vkDestroyInstance;
import static org.lwjgl.vulkan.VK10.vkDestroyPipeline;
import static org.lwjgl.vulkan.VK10.vkDestroyPipelineLayout;
import static org.lwjgl.vulkan.VK10.vkDestroyRenderPass;
import static org.lwjgl.vulkan.VK10.vkDestroySemaphore;
import static org.lwjgl.vulkan.VK10.vkDestroyShaderModule;
import static org.lwjgl.vulkan.VK10.vkDeviceWaitIdle;
import static org.lwjgl.vulkan.VK10.vkEndCommandBuffer;
import static org.lwjgl.vulkan.VK10.vkEnumerateDeviceExtensionProperties;
import static org.lwjgl.vulkan.VK10.vkEnumeratePhysicalDevices;
import static org.lwjgl.vulkan.VK10.vkFreeCommandBuffers;
import static org.lwjgl.vulkan.VK10.vkFreeMemory;
import static org.lwjgl.vulkan.VK10.vkGetBufferMemoryRequirements;
import static org.lwjgl.vulkan.VK10.vkGetDeviceQueue;
import static org.lwjgl.vulkan.VK10.vkGetPhysicalDeviceMemoryProperties;
import static org.lwjgl.vulkan.VK10.vkGetPhysicalDeviceProperties;
import static org.lwjgl.vulkan.VK10.vkGetPhysicalDeviceQueueFamilyProperties;
import static org.lwjgl.vulkan.VK10.vkMapMemory;
import static org.lwjgl.vulkan.VK10.vkQueueSubmit;
import static org.lwjgl.vulkan.VK10.vkResetCommandBuffer;
import static org.lwjgl.vulkan.VK10.vkResetFences;
import static org.lwjgl.vulkan.VK10.vkUnmapMemory;
import static org.lwjgl.vulkan.VK10.vkWaitForFences;

public final class VulkanBenchmarkApp {
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.ROOT);
    private static final String WINDOW_TITLE = "Vulkan Falling Squares Benchmark";
    private static final String ENTRY_POINT = "main";
    private static final int PUSH_CONSTANT_BYTES = 24; // uResolution(8) + uSquareSize(4) + padding(4) + uOffset(8)

    private static final String VS_SRC = """
            #version 450
            layout(location = 0) in vec2 aPos;
            layout(location = 1) in vec2 aOffset;

            layout(push_constant) uniform Push {
                vec2 uResolution;
                float uSquareSize;
                float padding;
                vec2 uOffset;
            } pushData;

            void main() {
                vec2 world = (aOffset + pushData.uOffset) + aPos * pushData.uSquareSize;
                vec2 ndc = vec2((world.x / pushData.uResolution.x) * 2.0 - 1.0,
                                1.0 - (world.y / pushData.uResolution.y) * 2.0);
                gl_Position = vec4(ndc, 0.0, 1.0);
            }
            """;

    private static final String FS_SRC = """
            #version 450
            layout(location = 0) out vec4 outColor;

            void main() {
                outColor = vec4(0.1, 0.95, 0.2, 1.0);
            }
            """;

    private final Config cfg;

    private GLFWErrorCallback errorCallback;
    private long window = NULL;

    private VkInstance instance;
    private long surface = VK_NULL_HANDLE;
    private VkPhysicalDevice physicalDevice;
    private int graphicsQueueFamily = -1;
    private int presentQueueFamily = -1;
    private VkDevice device;
    private VkQueue graphicsQueue;
    private VkQueue presentQueue;

    private long swapchain = VK_NULL_HANDLE;
    private long[] swapchainImages = new long[0];
    private long[] swapchainImageViews = new long[0];
    private long[] framebuffers = new long[0];
    private int swapchainImageFormat;
    private int swapchainWidth;
    private int swapchainHeight;

    private long renderPass = VK_NULL_HANDLE;
    private long pipelineLayout = VK_NULL_HANDLE;
    private long graphicsPipeline = VK_NULL_HANDLE;

    private long commandPool = VK_NULL_HANDLE;
    private VkCommandBuffer commandBuffer;

    private BufferAllocation vertexBuffer;
    private BufferAllocation instanceBuffer;
    private FloatBuffer instanceDataView;

    private long imageAvailableSemaphore = VK_NULL_HANDLE;
    private long renderFinishedSemaphore = VK_NULL_HANDLE;
    private long inFlightFence = VK_NULL_HANDLE;

    private World world;

    private VulkanBenchmarkApp(Config cfg) {
        this.cfg = cfg;
    }

    public static void main(String[] args) throws IOException {
        Config cfg = Config.fromArgs(args);
        VulkanBenchmarkApp app = new VulkanBenchmarkApp(cfg);
        Stats stats = null;
        try {
            app.initWindow();
            app.initVulkan();
            stats = app.runBenchmark();
            writeCsv(cfg, stats);
        } finally {
            app.cleanup();
        }

        if (stats != null) {
            System.out.printf(Locale.ROOT,
                    "Vulkan benchmark (%s) hotovo. Squares=%d, Frames=%d, avg=%.3f ms, p95=%.3f ms, fps=%.1f%n",
                    cfg.scenario,
                    cfg.squares,
                    stats.frames(),
                    stats.avgMs(),
                    stats.percentile(95.0),
                    stats.avgMs() > 0.0 ? 1000.0 / stats.avgMs() : 0.0
            );
        }
    }

    private void initWindow() {
        errorCallback = GLFWErrorCallback.createPrint(System.err);
        errorCallback.set();
        if (!glfwInit()) {
            throw new IllegalStateException("GLFW init failed");
        }
        if (!glfwVulkanSupported()) {
            throw new IllegalStateException("Vulkan neni dostupny pres GLFW");
        }

        glfwWindowHint(GLFW_CLIENT_API, GLFW_NO_API);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
        window = glfwCreateWindow(cfg.width, cfg.height, WINDOW_TITLE, NULL, NULL);
        if (window == NULL) {
            throw new IllegalStateException("Window creation failed");
        }
        glfwShowWindow(window);
    }

    private void initVulkan() {
        createInstance();
        createSurface();
        pickPhysicalDevice();
        createLogicalDevice();
        createSwapchain();
        createRenderPass();
        createGraphicsPipeline();
        createFramebuffers();
        createCommandPool();
        createBuffers();
        createCommandBuffer();
        createSyncObjects();

        world = new World(cfg.squares, swapchainWidth, swapchainHeight);
        if ("multi_draw".equals(cfg.scenario)) {
            // aOffset musí být vždy (0,0) – pozice přichází z push constants
            instanceDataView.put(0, 0.0f);
            instanceDataView.put(1, 0.0f);
        } else {
            uploadInstanceData();
        }
    }

    private Stats runBenchmark() {
        Stats stats = new Stats();
        double warmupEnd = glfwGetTime() + cfg.warmupSeconds;
        double measureEnd = warmupEnd + cfg.measureSeconds;
        double last = glfwGetTime();

        while (!glfwWindowShouldClose(window)) {
            double now = glfwGetTime();
            float dt = (float) (now - last);
            last = now;

            glfwPollEvents();
            if (glfwGetKey(window, GLFW_KEY_ESCAPE) == GLFW_PRESS) {
                glfwSetWindowShouldClose(window, true);
            }

            double frameStart = glfwGetTime();

            world.update(dt, swapchainWidth, swapchainHeight);
            if (!"multi_draw".equals(cfg.scenario)) {
                uploadInstanceData();
            }
            drawFrame();

            double frameEnd = glfwGetTime();

            if (now > warmupEnd && now <= measureEnd) {
                stats.add((frameEnd - frameStart) * 1000.0);
            }
            if (now > measureEnd) {
                glfwSetWindowShouldClose(window, true);
            }
        }

        vkDeviceWaitIdle(device);
        return stats;
    }

    private void createInstance() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer requiredExtensions = glfwGetRequiredInstanceExtensions();
            if (requiredExtensions == null) {
                throw new IllegalStateException("GLFW neposkytlo Vulkan extensions");
            }

            VkApplicationInfo app = VkApplicationInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_APPLICATION_INFO)
                    .pApplicationName(stack.UTF8(WINDOW_TITLE))
                    .applicationVersion(VK_MAKE_VERSION(1, 0, 0))
                    .pEngineName(stack.UTF8("None"))
                    .engineVersion(VK_MAKE_VERSION(1, 0, 0))
                    .apiVersion(VK_API_VERSION_1_0);

            VkInstanceCreateInfo create = VkInstanceCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO)
                    .pApplicationInfo(app)
                    .ppEnabledExtensionNames(requiredExtensions);

            PointerBuffer pInstance = stack.mallocPointer(1);
            check(vkCreateInstance(create, null, pInstance), "vkCreateInstance");
            instance = new VkInstance(pInstance.get(0), create);
        }
    }

    private void createSurface() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            LongBuffer pSurface = stack.mallocLong(1);
            check(glfwCreateWindowSurface(instance, window, null, pSurface), "glfwCreateWindowSurface");
            surface = pSurface.get(0);
        }
    }

    private void pickPhysicalDevice() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pCount = stack.ints(0);
            check(vkEnumeratePhysicalDevices(instance, pCount, null), "vkEnumeratePhysicalDevices(count)");
            if (pCount.get(0) == 0) {
                throw new IllegalStateException("Nenalezeno Vulkan GPU");
            }

            PointerBuffer devices = stack.mallocPointer(pCount.get(0));
            check(vkEnumeratePhysicalDevices(instance, pCount, devices), "vkEnumeratePhysicalDevices(list)");

            VkPhysicalDevice bestDevice = null;
            QueueFamilyIndices bestIndices = null;
            int bestScore = Integer.MIN_VALUE;

            for (int i = 0; i < devices.capacity(); i++) {
                VkPhysicalDevice candidate = new VkPhysicalDevice(devices.get(i), instance);
                QueueFamilyIndices indices = findQueueFamilies(candidate);
                if (!indices.isComplete() || !hasSwapchainSupport(candidate) || !supportsSwapchainExtension(candidate)) {
                    continue;
                }

                int score = scorePhysicalDevice(candidate);
                if (score > bestScore) {
                    bestScore = score;
                    bestDevice = candidate;
                    bestIndices = indices;
                }
            }

            if (bestDevice == null || bestIndices == null) {
                throw new IllegalStateException("Nenalezeno kompatibilni Vulkan zarizeni se swapchain podporou");
            }

            physicalDevice = bestDevice;
            graphicsQueueFamily = bestIndices.graphicsFamily;
            presentQueueFamily = bestIndices.presentFamily;
        }
    }

    private int scorePhysicalDevice(VkPhysicalDevice candidate) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkPhysicalDeviceProperties props = VkPhysicalDeviceProperties.malloc(stack);
            vkGetPhysicalDeviceProperties(candidate, props);
            int score = 0;
            if (props.deviceType() == VK_PHYSICAL_DEVICE_TYPE_DISCRETE_GPU) {
                score += 1_000;
            }
            score += props.limits().maxImageDimension2D();
            return score;
        }
    }

    private QueueFamilyIndices findQueueFamilies(VkPhysicalDevice candidate) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pCount = stack.ints(0);
            vkGetPhysicalDeviceQueueFamilyProperties(candidate, pCount, null);
            VkQueueFamilyProperties.Buffer props = VkQueueFamilyProperties.malloc(pCount.get(0), stack);
            vkGetPhysicalDeviceQueueFamilyProperties(candidate, pCount, props);

            QueueFamilyIndices indices = new QueueFamilyIndices();
            IntBuffer presentSupport = stack.ints(VK_FALSE);

            for (int i = 0; i < props.capacity(); i++) {
                if ((props.get(i).queueFlags() & VK_QUEUE_GRAPHICS_BIT) != 0) {
                    indices.graphicsFamily = i;
                }

                check(vkGetPhysicalDeviceSurfaceSupportKHR(candidate, i, surface, presentSupport), "vkGetPhysicalDeviceSurfaceSupportKHR");
                if (presentSupport.get(0) == VK10.VK_TRUE) {
                    indices.presentFamily = i;
                }

                if (indices.isComplete()) {
                    break;
                }
            }
            return indices;
        }
    }

    private boolean supportsSwapchainExtension(VkPhysicalDevice candidate) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pCount = stack.ints(0);
            check(vkEnumerateDeviceExtensionProperties(candidate, (ByteBuffer) null, pCount, null), "vkEnumerateDeviceExtensionProperties(count)");
            VkExtensionProperties.Buffer properties = VkExtensionProperties.malloc(pCount.get(0), stack);
            check(vkEnumerateDeviceExtensionProperties(candidate, (ByteBuffer) null, pCount, properties), "vkEnumerateDeviceExtensionProperties(list)");
            for (int i = 0; i < properties.capacity(); i++) {
                if (VK_KHR_SWAPCHAIN_EXTENSION_NAME.equals(properties.get(i).extensionNameString())) {
                    return true;
                }
            }
            return false;
        }
    }

    private boolean hasSwapchainSupport(VkPhysicalDevice candidate) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer count = stack.ints(0);
            check(vkGetPhysicalDeviceSurfaceFormatsKHR(candidate, surface, count, null), "vkGetPhysicalDeviceSurfaceFormatsKHR(count)");
            if (count.get(0) == 0) {
                return false;
            }

            count.rewind();
            check(vkGetPhysicalDeviceSurfacePresentModesKHR(candidate, surface, count, null), "vkGetPhysicalDeviceSurfacePresentModesKHR(count)");
            return count.get(0) > 0;
        }
    }

    private void createLogicalDevice() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            Set<Integer> uniqueQueues = new LinkedHashSet<>();
            uniqueQueues.add(graphicsQueueFamily);
            uniqueQueues.add(presentQueueFamily);

            VkDeviceQueueCreateInfo.Buffer queueInfos = VkDeviceQueueCreateInfo.calloc(uniqueQueues.size(), stack);
            FloatBuffer priority = stack.floats(1.0f);
            int index = 0;
            for (int queueFamily : uniqueQueues) {
                queueInfos.get(index)
                        .sType(VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO)
                        .queueFamilyIndex(queueFamily)
                        .pQueuePriorities(priority);
                index++;
            }

            PointerBuffer extensions = stack.pointers(stack.UTF8(VK_KHR_SWAPCHAIN_EXTENSION_NAME));

            VkDeviceCreateInfo create = VkDeviceCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_DEVICE_CREATE_INFO)
                    .pQueueCreateInfos(queueInfos)
                    .ppEnabledExtensionNames(extensions);

            PointerBuffer pDevice = stack.mallocPointer(1);
            check(vkCreateDevice(physicalDevice, create, null, pDevice), "vkCreateDevice");
            device = new VkDevice(pDevice.get(0), physicalDevice, create);

            PointerBuffer pQueue = stack.mallocPointer(1);
            vkGetDeviceQueue(device, graphicsQueueFamily, 0, pQueue);
            graphicsQueue = new VkQueue(pQueue.get(0), device);
            vkGetDeviceQueue(device, presentQueueFamily, 0, pQueue);
            presentQueue = new VkQueue(pQueue.get(0), device);
        }
    }

    private void createSwapchain() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkSurfaceCapabilitiesKHR capabilities = VkSurfaceCapabilitiesKHR.malloc(stack);
            check(vkGetPhysicalDeviceSurfaceCapabilitiesKHR(physicalDevice, surface, capabilities), "vkGetPhysicalDeviceSurfaceCapabilitiesKHR");

            IntBuffer formatCount = stack.ints(0);
            check(vkGetPhysicalDeviceSurfaceFormatsKHR(physicalDevice, surface, formatCount, null), "vkGetPhysicalDeviceSurfaceFormatsKHR(count)");
            VkSurfaceFormatKHR.Buffer formats = VkSurfaceFormatKHR.malloc(formatCount.get(0), stack);
            check(vkGetPhysicalDeviceSurfaceFormatsKHR(physicalDevice, surface, formatCount, formats), "vkGetPhysicalDeviceSurfaceFormatsKHR(list)");

            IntBuffer presentModeCount = stack.ints(0);
            check(vkGetPhysicalDeviceSurfacePresentModesKHR(physicalDevice, surface, presentModeCount, null), "vkGetPhysicalDeviceSurfacePresentModesKHR(count)");
            IntBuffer presentModes = stack.mallocInt(presentModeCount.get(0));
            check(vkGetPhysicalDeviceSurfacePresentModesKHR(physicalDevice, surface, presentModeCount, presentModes), "vkGetPhysicalDeviceSurfacePresentModesKHR(list)");

            VkSurfaceFormatKHR surfaceFormat = chooseSurfaceFormat(formats);
            int presentMode = choosePresentMode(presentModes);
            VkExtent2D extent = chooseExtent(capabilities, stack);

            IntBuffer imageCountBuffer = stack.ints(capabilities.minImageCount() + 1);
            if (capabilities.maxImageCount() > 0 && imageCountBuffer.get(0) > capabilities.maxImageCount()) {
                imageCountBuffer.put(0, capabilities.maxImageCount());
            }

            VkSwapchainCreateInfoKHR create = VkSwapchainCreateInfoKHR.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_SWAPCHAIN_CREATE_INFO_KHR)
                    .surface(surface)
                    .minImageCount(imageCountBuffer.get(0))
                    .imageFormat(surfaceFormat.format())
                    .imageColorSpace(surfaceFormat.colorSpace())
                    .imageExtent(extent)
                    .imageArrayLayers(1)
                    .imageUsage(VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT)
                    .preTransform(capabilities.currentTransform() == 0 ? VK_SURFACE_TRANSFORM_IDENTITY_BIT_KHR : capabilities.currentTransform())
                    .compositeAlpha(VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR)
                    .presentMode(presentMode)
                    .clipped(true)
                    .oldSwapchain(VK_NULL_HANDLE);

            if (graphicsQueueFamily != presentQueueFamily) {
                create.imageSharingMode(VK_SHARING_MODE_CONCURRENT)
                        .pQueueFamilyIndices(stack.ints(graphicsQueueFamily, presentQueueFamily));
            } else {
                create.imageSharingMode(VK_SHARING_MODE_EXCLUSIVE);
            }

            LongBuffer pSwapchain = stack.mallocLong(1);
            check(vkCreateSwapchainKHR(device, create, null, pSwapchain), "vkCreateSwapchainKHR");
            swapchain = pSwapchain.get(0);
            swapchainImageFormat = surfaceFormat.format();
            swapchainWidth = extent.width();
            swapchainHeight = extent.height();

            IntBuffer pImageCount = stack.ints(0);
            check(vkGetSwapchainImagesKHR(device, swapchain, pImageCount, null), "vkGetSwapchainImagesKHR(count)");
            LongBuffer imageBuffer = stack.mallocLong(pImageCount.get(0));
            check(vkGetSwapchainImagesKHR(device, swapchain, pImageCount, imageBuffer), "vkGetSwapchainImagesKHR(list)");

            swapchainImages = new long[pImageCount.get(0)];
            swapchainImageViews = new long[pImageCount.get(0)];
            for (int i = 0; i < swapchainImages.length; i++) {
                swapchainImages[i] = imageBuffer.get(i);
                swapchainImageViews[i] = createImageView(swapchainImages[i], swapchainImageFormat);
            }
        }
    }

    private VkSurfaceFormatKHR chooseSurfaceFormat(VkSurfaceFormatKHR.Buffer formats) {
        for (int i = 0; i < formats.capacity(); i++) {
            VkSurfaceFormatKHR format = formats.get(i);
            if (format.format() == VK_FORMAT_B8G8R8A8_SRGB && format.colorSpace() == VK_COLOR_SPACE_SRGB_NONLINEAR_KHR) {
                return format;
            }
        }
        return formats.get(0);
    }

    private int choosePresentMode(IntBuffer presentModes) {
        if (!cfg.vsync) {
            for (int i = 0; i < presentModes.capacity(); i++) {
                if (presentModes.get(i) == VK_PRESENT_MODE_IMMEDIATE_KHR) {
                    return VK_PRESENT_MODE_IMMEDIATE_KHR;
                }
            }
        }
        return VK_PRESENT_MODE_FIFO_KHR;
    }

    private VkExtent2D chooseExtent(VkSurfaceCapabilitiesKHR capabilities, MemoryStack stack) {
        if (capabilities.currentExtent().width() != 0xFFFFFFFF) {
            return VkExtent2D.malloc(stack).set(capabilities.currentExtent());
        }

        IntBuffer width = stack.ints(0);
        IntBuffer height = stack.ints(0);
        while (true) {
            glfwGetFramebufferSize(window, width, height);
            if (width.get(0) != 0 && height.get(0) != 0) {
                break;
            }
            glfwWaitEvents();
        }

        VkExtent2D extent = VkExtent2D.malloc(stack);
        extent.width(clamp(width.get(0), capabilities.minImageExtent().width(), capabilities.maxImageExtent().width()));
        extent.height(clamp(height.get(0), capabilities.minImageExtent().height(), capabilities.maxImageExtent().height()));
        return extent;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private long createImageView(long image, int format) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkImageSubresourceRange subresourceRange = VkImageSubresourceRange.calloc(stack)
                    .aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
                    .baseMipLevel(0)
                    .levelCount(1)
                    .baseArrayLayer(0)
                    .layerCount(1);

            VkImageViewCreateInfo create = VkImageViewCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO)
                    .image(image)
                    .viewType(VK_IMAGE_VIEW_TYPE_2D)
                    .format(format)
                    .subresourceRange(subresourceRange);

            LongBuffer pView = stack.mallocLong(1);
            check(vkCreateImageView(device, create, null, pView), "vkCreateImageView");
            return pView.get(0);
        }
    }

    private void createRenderPass() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkAttachmentDescription.Buffer attachments = VkAttachmentDescription.calloc(1, stack);
            attachments.get(0)
                    .format(swapchainImageFormat)
                    .samples(VK_SAMPLE_COUNT_1_BIT)
                    .loadOp(VK_ATTACHMENT_LOAD_OP_CLEAR)
                    .storeOp(VK_ATTACHMENT_STORE_OP_STORE)
                    .stencilLoadOp(VK_ATTACHMENT_LOAD_OP_DONT_CARE)
                    .stencilStoreOp(VK_ATTACHMENT_STORE_OP_DONT_CARE)
                    .initialLayout(VK_IMAGE_LAYOUT_UNDEFINED)
                    .finalLayout(VK_IMAGE_LAYOUT_PRESENT_SRC_KHR);

            VkAttachmentReference.Buffer colorAttachmentRef = VkAttachmentReference.calloc(1, stack);
            colorAttachmentRef.get(0)
                    .attachment(0)
                    .layout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL);

            VkSubpassDescription.Buffer subpasses = VkSubpassDescription.calloc(1, stack);
            subpasses.get(0)
                    .pipelineBindPoint(VK_PIPELINE_BIND_POINT_GRAPHICS)
                    .colorAttachmentCount(1)
                    .pColorAttachments(colorAttachmentRef);

            VkSubpassDependency.Buffer dependency = VkSubpassDependency.calloc(1, stack);
            dependency.get(0)
                    .srcSubpass(VK_SUBPASS_EXTERNAL)
                    .dstSubpass(0)
                    .srcStageMask(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT)
                    .dstStageMask(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT)
                    .dstAccessMask(VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT);

            VkRenderPassCreateInfo create = VkRenderPassCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_RENDER_PASS_CREATE_INFO)
                    .pAttachments(attachments)
                    .pSubpasses(subpasses)
                    .pDependencies(dependency);

            LongBuffer pRenderPass = stack.mallocLong(1);
            check(vkCreateRenderPass(device, create, null, pRenderPass), "vkCreateRenderPass");
            renderPass = pRenderPass.get(0);
        }
    }

    private void createGraphicsPipeline() {
        long vertShaderModule = compileShaderModule(VS_SRC, shaderc_glsl_vertex_shader, "falling_squares.vert");
        long fragShaderModule = compileShaderModule(FS_SRC, shaderc_glsl_fragment_shader, "falling_squares.frag");

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkPipelineShaderStageCreateInfo.Buffer shaderStages = VkPipelineShaderStageCreateInfo.calloc(2, stack);
            shaderStages.get(0)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO)
                    .stage(VK_SHADER_STAGE_VERTEX_BIT)
                    .module(vertShaderModule)
                    .pName(stack.UTF8(ENTRY_POINT));
            shaderStages.get(1)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO)
                    .stage(VK_SHADER_STAGE_FRAGMENT_BIT)
                    .module(fragShaderModule)
                    .pName(stack.UTF8(ENTRY_POINT));

            VkVertexInputBindingDescription.Buffer bindings = VkVertexInputBindingDescription.calloc(2, stack);
            bindings.get(0)
                    .binding(0)
                    .stride(2 * Float.BYTES)
                    .inputRate(VK_VERTEX_INPUT_RATE_VERTEX);
            bindings.get(1)
                    .binding(1)
                    .stride(2 * Float.BYTES)
                    .inputRate(VK_VERTEX_INPUT_RATE_INSTANCE);

            VkVertexInputAttributeDescription.Buffer attributes = VkVertexInputAttributeDescription.calloc(2, stack);
            attributes.get(0)
                    .location(0)
                    .binding(0)
                    .format(VK_FORMAT_R32G32_SFLOAT)
                    .offset(0);
            attributes.get(1)
                    .location(1)
                    .binding(1)
                    .format(VK_FORMAT_R32G32_SFLOAT)
                    .offset(0);

            VkPipelineVertexInputStateCreateInfo vertexInput = VkPipelineVertexInputStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_VERTEX_INPUT_STATE_CREATE_INFO)
                    .pVertexBindingDescriptions(bindings)
                    .pVertexAttributeDescriptions(attributes);

            VkPipelineInputAssemblyStateCreateInfo inputAssembly = VkPipelineInputAssemblyStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_INPUT_ASSEMBLY_STATE_CREATE_INFO)
                    .topology(VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST)
                    .primitiveRestartEnable(false);

            VkViewport.Buffer viewport = VkViewport.calloc(1, stack);
            viewport.get(0)
                    .x(0.0f)
                    .y(0.0f)
                    .width(swapchainWidth)
                    .height(swapchainHeight)
                    .minDepth(0.0f)
                    .maxDepth(1.0f);

            VkRect2D.Buffer scissor = VkRect2D.calloc(1, stack);
            scissor.get(0)
                    .offset(VkOffset2D.calloc(stack).set(0, 0))
                    .extent(VkExtent2D.calloc(stack).set(swapchainWidth, swapchainHeight));

            VkPipelineViewportStateCreateInfo viewportState = VkPipelineViewportStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_VIEWPORT_STATE_CREATE_INFO)
                    .viewportCount(1)
                    .pViewports(viewport)
                    .scissorCount(1)
                    .pScissors(scissor);

            VkPipelineRasterizationStateCreateInfo rasterizer = VkPipelineRasterizationStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_RASTERIZATION_STATE_CREATE_INFO)
                    .depthClampEnable(false)
                    .rasterizerDiscardEnable(false)
                    .polygonMode(VK_POLYGON_MODE_FILL)
                    .lineWidth(1.0f)
                    .cullMode(VK_CULL_MODE_NONE)
                    .frontFace(VK_FRONT_FACE_COUNTER_CLOCKWISE)
                    .depthBiasEnable(false);

            VkPipelineMultisampleStateCreateInfo multisampling = VkPipelineMultisampleStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_MULTISAMPLE_STATE_CREATE_INFO)
                    .sampleShadingEnable(false)
                    .rasterizationSamples(VK_SAMPLE_COUNT_1_BIT);

            VkPipelineColorBlendAttachmentState.Buffer colorBlendAttachment = VkPipelineColorBlendAttachmentState.calloc(1, stack);
            colorBlendAttachment.get(0)
                    .colorWriteMask(VK_COLOR_COMPONENT_R_BIT | VK_COLOR_COMPONENT_G_BIT | VK_COLOR_COMPONENT_B_BIT | VK_COLOR_COMPONENT_A_BIT)
                    .blendEnable(false)
                    .srcColorBlendFactor(VK_BLEND_FACTOR_ONE)
                    .dstColorBlendFactor(VK_BLEND_FACTOR_ZERO)
                    .colorBlendOp(VK_BLEND_OP_ADD)
                    .srcAlphaBlendFactor(VK_BLEND_FACTOR_ONE)
                    .dstAlphaBlendFactor(VK_BLEND_FACTOR_ZERO)
                    .alphaBlendOp(VK_BLEND_OP_ADD);

            VkPipelineColorBlendStateCreateInfo colorBlending = VkPipelineColorBlendStateCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_COLOR_BLEND_STATE_CREATE_INFO)
                    .logicOpEnable(false)
                    .logicOp(VK_LOGIC_OP_COPY)
                    .pAttachments(colorBlendAttachment);

            VkPushConstantRange.Buffer pushConstantRange = VkPushConstantRange.calloc(1, stack);
            pushConstantRange.get(0)
                    .stageFlags(VK_SHADER_STAGE_VERTEX_BIT)
                    .offset(0)
                    .size(PUSH_CONSTANT_BYTES);

            VkPipelineLayoutCreateInfo layoutInfo = VkPipelineLayoutCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PIPELINE_LAYOUT_CREATE_INFO)
                    .pPushConstantRanges(pushConstantRange);

            LongBuffer pPipelineLayout = stack.mallocLong(1);
            check(vkCreatePipelineLayout(device, layoutInfo, null, pPipelineLayout), "vkCreatePipelineLayout");
            pipelineLayout = pPipelineLayout.get(0);

            VkGraphicsPipelineCreateInfo.Buffer pipelineInfo = VkGraphicsPipelineCreateInfo.calloc(1, stack);
            pipelineInfo.get(0)
                    .sType(VK_STRUCTURE_TYPE_GRAPHICS_PIPELINE_CREATE_INFO)
                    .pStages(shaderStages)
                    .pVertexInputState(vertexInput)
                    .pInputAssemblyState(inputAssembly)
                    .pViewportState(viewportState)
                    .pRasterizationState(rasterizer)
                    .pMultisampleState(multisampling)
                    .pColorBlendState(colorBlending)
                    .layout(pipelineLayout)
                    .renderPass(renderPass)
                    .subpass(0);

            LongBuffer pPipeline = stack.mallocLong(1);
            check(vkCreateGraphicsPipelines(device, VK_NULL_HANDLE, pipelineInfo, null, pPipeline), "vkCreateGraphicsPipelines");
            graphicsPipeline = pPipeline.get(0);
        } finally {
            vkDestroyShaderModule(device, fragShaderModule, null);
            vkDestroyShaderModule(device, vertShaderModule, null);
        }
    }

    private long compileShaderModule(String source, int shaderKind, String fileName) {
        long compiler = shaderc_compiler_initialize();
        if (compiler == NULL) {
            throw new IllegalStateException("Shader compiler init failed");
        }

        long result = NULL;
        try {
            result = shaderc_compile_into_spv(compiler, source, shaderKind, fileName, ENTRY_POINT, NULL);
            if (result == NULL) {
                throw new IllegalStateException("Shader compilation failed for " + fileName);
            }
            if (shaderc_result_get_compilation_status(result) != shaderc_compilation_status_success) {
                throw new IllegalStateException("Shader compile failed for " + fileName + ": " + shaderc_result_get_error_message(result));
            }

            ByteBuffer spirv = shaderc_result_get_bytes(result);
            try (MemoryStack stack = MemoryStack.stackPush()) {
                VkShaderModuleCreateInfo create = VkShaderModuleCreateInfo.calloc(stack)
                        .sType(VK_STRUCTURE_TYPE_SHADER_MODULE_CREATE_INFO)
                        .pCode(spirv);
                LongBuffer pModule = stack.mallocLong(1);
                check(vkCreateShaderModule(device, create, null, pModule), "vkCreateShaderModule");
                return pModule.get(0);
            }
        } finally {
            if (result != NULL) {
                shaderc_result_release(result);
            }
            shaderc_compiler_release(compiler);
        }
    }

    private void createFramebuffers() {
        framebuffers = new long[swapchainImageViews.length];
        try (MemoryStack stack = MemoryStack.stackPush()) {
            LongBuffer attachment = stack.mallocLong(1);
            VkFramebufferCreateInfo create = VkFramebufferCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_FRAMEBUFFER_CREATE_INFO)
                    .renderPass(renderPass)
                    .width(swapchainWidth)
                    .height(swapchainHeight)
                    .layers(1);

            LongBuffer pFramebuffer = stack.mallocLong(1);
            for (int i = 0; i < swapchainImageViews.length; i++) {
                attachment.put(0, swapchainImageViews[i]);
                create.pAttachments(attachment);
                check(vkCreateFramebuffer(device, create, null, pFramebuffer), "vkCreateFramebuffer");
                framebuffers[i] = pFramebuffer.get(0);
            }
        }
    }

    private void createCommandPool() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandPoolCreateInfo create = VkCommandPoolCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO)
                    .flags(VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT)
                    .queueFamilyIndex(graphicsQueueFamily);

            LongBuffer pPool = stack.mallocLong(1);
            check(vkCreateCommandPool(device, create, null, pPool), "vkCreateCommandPool");
            commandPool = pPool.get(0);
        }
    }

    private void createBuffers() {
        float[] quad = {
                -0.5f, -0.5f,
                 0.5f, -0.5f,
                 0.5f,  0.5f,
                -0.5f, -0.5f,
                 0.5f,  0.5f,
                -0.5f,  0.5f
        };

        vertexBuffer = createBuffer((long) quad.length * Float.BYTES, VK_BUFFER_USAGE_VERTEX_BUFFER_BIT,
                VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT);
        uploadStaticFloatBuffer(vertexBuffer, quad);

        instanceBuffer = createBuffer((long) cfg.squares * 2L * Float.BYTES, VK_BUFFER_USAGE_VERTEX_BUFFER_BIT,
                VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT);
        instanceDataView = mapFloatBuffer(instanceBuffer);
    }

    private BufferAllocation createBuffer(long size, int usage, int properties) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkBufferCreateInfo bufferInfo = VkBufferCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_BUFFER_CREATE_INFO)
                    .size(size)
                    .usage(usage)
                    .sharingMode(VK_SHARING_MODE_EXCLUSIVE);

            LongBuffer pBuffer = stack.mallocLong(1);
            check(vkCreateBuffer(device, bufferInfo, null, pBuffer), "vkCreateBuffer");

            VkMemoryRequirements requirements = VkMemoryRequirements.malloc(stack);
            vkGetBufferMemoryRequirements(device, pBuffer.get(0), requirements);

            VkMemoryAllocateInfo alloc = VkMemoryAllocateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO)
                    .allocationSize(requirements.size())
                    .memoryTypeIndex(findMemoryType(requirements.memoryTypeBits(), properties));

            LongBuffer pMemory = stack.mallocLong(1);
            check(vkAllocateMemory(device, alloc, null, pMemory), "vkAllocateMemory");
            check(vkBindBufferMemory(device, pBuffer.get(0), pMemory.get(0), 0), "vkBindBufferMemory");
            return new BufferAllocation(pBuffer.get(0), pMemory.get(0), size);
        }
    }

    private int findMemoryType(int typeFilter, int properties) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkPhysicalDeviceMemoryProperties memoryProperties = VkPhysicalDeviceMemoryProperties.malloc(stack);
            vkGetPhysicalDeviceMemoryProperties(physicalDevice, memoryProperties);
            for (int i = 0; i < memoryProperties.memoryTypeCount(); i++) {
                if ((typeFilter & (1 << i)) != 0 && (memoryProperties.memoryTypes(i).propertyFlags() & properties) == properties) {
                    return i;
                }
            }
        }
        throw new IllegalStateException("Nenalezen vhodny Vulkan memory type");
    }

    private void uploadStaticFloatBuffer(BufferAllocation allocation, float[] data) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer pData = stack.mallocPointer(1);
            check(vkMapMemory(device, allocation.memory, 0, allocation.size, 0, pData), "vkMapMemory");
            ByteBuffer buffer = memByteBuffer(pData.get(0), (int) allocation.size).order(ByteOrder.nativeOrder());
            buffer.asFloatBuffer().put(data);
            vkUnmapMemory(device, allocation.memory);
        }
    }

    private FloatBuffer mapFloatBuffer(BufferAllocation allocation) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer pData = stack.mallocPointer(1);
            check(vkMapMemory(device, allocation.memory, 0, allocation.size, 0, pData), "vkMapMemory");
            ByteBuffer buffer = memByteBuffer(pData.get(0), (int) allocation.size).order(ByteOrder.nativeOrder());
            return buffer.asFloatBuffer();
        }
    }

    private void uploadInstanceData() {
        for (int i = 0; i < cfg.squares; i++) {
            int base = i * 2;
            instanceDataView.put(base, world.x[i]);
            instanceDataView.put(base + 1, world.y[i]);
        }
    }

    private void createCommandBuffer() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandBufferAllocateInfo alloc = VkCommandBufferAllocateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO)
                    .commandPool(commandPool)
                    .level(VK_COMMAND_BUFFER_LEVEL_PRIMARY)
                    .commandBufferCount(1);

            PointerBuffer pCmd = stack.mallocPointer(1);
            check(vkAllocateCommandBuffers(device, alloc, pCmd), "vkAllocateCommandBuffers");
            commandBuffer = new VkCommandBuffer(pCmd.get(0), device);
        }
    }

    private void createSyncObjects() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkSemaphoreCreateInfo semaphoreInfo = VkSemaphoreCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO);
            VkFenceCreateInfo fenceInfo = VkFenceCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_FENCE_CREATE_INFO)
                    .flags(VK_FENCE_CREATE_SIGNALED_BIT);

            LongBuffer pHandle = stack.mallocLong(1);
            check(vkCreateSemaphore(device, semaphoreInfo, null, pHandle), "vkCreateSemaphore(imageAvailable)");
            imageAvailableSemaphore = pHandle.get(0);

            check(vkCreateSemaphore(device, semaphoreInfo, null, pHandle), "vkCreateSemaphore(renderFinished)");
            renderFinishedSemaphore = pHandle.get(0);

            check(vkCreateFence(device, fenceInfo, null, pHandle), "vkCreateFence");
            inFlightFence = pHandle.get(0);
        }
    }

    private void drawFrame() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            check(vkWaitForFences(device, stack.longs(inFlightFence), true, Long.MAX_VALUE), "vkWaitForFences");

            IntBuffer imageIndex = stack.ints(0);
            int acquireResult = vkAcquireNextImageKHR(device, swapchain, Long.MAX_VALUE, imageAvailableSemaphore, VK_NULL_HANDLE, imageIndex);
            if (acquireResult == VK_ERROR_OUT_OF_DATE_KHR) {
                recreateSwapchain();
                return;
            }
            if (acquireResult != VK_SUCCESS && acquireResult != VK_SUBOPTIMAL_KHR) {
                throw new IllegalStateException("vkAcquireNextImageKHR failed, code=" + acquireResult);
            }

            check(vkResetFences(device, stack.longs(inFlightFence)), "vkResetFences");
            check(vkResetCommandBuffer(commandBuffer, 0), "vkResetCommandBuffer");
            recordCommandBuffer(commandBuffer, imageIndex.get(0));

            VkSubmitInfo submit = VkSubmitInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_SUBMIT_INFO)
                    .pWaitSemaphores(stack.longs(imageAvailableSemaphore))
                    .pWaitDstStageMask(stack.ints(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT))
                    .pCommandBuffers(stack.pointers(commandBuffer.address()))
                    .pSignalSemaphores(stack.longs(renderFinishedSemaphore));
            check(vkQueueSubmit(graphicsQueue, submit, inFlightFence), "vkQueueSubmit");

            VkPresentInfoKHR present = VkPresentInfoKHR.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_PRESENT_INFO_KHR)
                    .pWaitSemaphores(stack.longs(renderFinishedSemaphore))
                    .swapchainCount(1)
                    .pSwapchains(stack.longs(swapchain))
                    .pImageIndices(imageIndex);

            int presentResult = vkQueuePresentKHR(presentQueue, present);
            if (presentResult == VK_ERROR_OUT_OF_DATE_KHR || presentResult == VK_SUBOPTIMAL_KHR) {
                recreateSwapchain();
            } else if (presentResult != VK_SUCCESS) {
                throw new IllegalStateException("vkQueuePresentKHR failed, code=" + presentResult);
            }
        }
    }

    private void recordCommandBuffer(VkCommandBuffer cmd, int imageIndex) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandBufferBeginInfo begin = VkCommandBufferBeginInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO)
                    .flags(VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT);
            check(vkBeginCommandBuffer(cmd, begin), "vkBeginCommandBuffer");

            VkClearValue.Buffer clearValues = VkClearValue.calloc(1, stack);
            clearValues.get(0).color()
                    .float32(0, 0.02f)
                    .float32(1, 0.05f)
                    .float32(2, 0.02f)
                    .float32(3, 1.0f);

            VkRenderPassBeginInfo renderPassInfo = VkRenderPassBeginInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_RENDER_PASS_BEGIN_INFO)
                    .renderPass(renderPass)
                    .framebuffer(framebuffers[imageIndex])
                    .renderArea(VkRect2D.calloc(stack)
                            .offset(VkOffset2D.calloc(stack).set(0, 0))
                            .extent(VkExtent2D.calloc(stack).set(swapchainWidth, swapchainHeight)))
                    .pClearValues(clearValues);

            vkCmdBeginRenderPass(cmd, renderPassInfo, VK_SUBPASS_CONTENTS_INLINE);
            vkCmdBindPipeline(cmd, VK_PIPELINE_BIND_POINT_GRAPHICS, graphicsPipeline);
            vkCmdBindVertexBuffers(cmd, 0, stack.longs(vertexBuffer.buffer, instanceBuffer.buffer), stack.longs(0L, 0L));

            if ("multi_draw".equals(cfg.scenario)) {
                // Každý čtverec = samostatný draw call s pozicí v push constants
                ByteBuffer pushConstants = stack.malloc(PUSH_CONSTANT_BYTES).order(ByteOrder.nativeOrder());
                pushConstants.putFloat(0, swapchainWidth);
                pushConstants.putFloat(4, swapchainHeight);
                pushConstants.putFloat(8, cfg.squareSize);
                pushConstants.putFloat(12, 0.0f); // padding
                for (int i = 0; i < cfg.squares; i++) {
                    pushConstants.putFloat(16, world.x[i]);
                    pushConstants.putFloat(20, world.y[i]);
                    pushConstants.position(0).limit(PUSH_CONSTANT_BYTES);
                    vkCmdPushConstants(cmd, pipelineLayout, VK_SHADER_STAGE_VERTEX_BIT, 0, pushConstants);
                    vkCmdDraw(cmd, 6, 1, 0, 0);
                }
            } else {
                // Instanced: jeden draw call
                ByteBuffer pushConstants = stack.malloc(PUSH_CONSTANT_BYTES).order(ByteOrder.nativeOrder());
                pushConstants.putFloat(0, swapchainWidth);
                pushConstants.putFloat(4, swapchainHeight);
                pushConstants.putFloat(8, cfg.squareSize);
                pushConstants.putFloat(12, 0.0f); // padding
                pushConstants.putFloat(16, 0.0f); // uOffset.x = 0
                pushConstants.putFloat(20, 0.0f); // uOffset.y = 0
                pushConstants.position(0).limit(PUSH_CONSTANT_BYTES);
                vkCmdPushConstants(cmd, pipelineLayout, VK_SHADER_STAGE_VERTEX_BIT, 0, pushConstants);
                vkCmdDraw(cmd, 6, cfg.squares, 0, 0);
            }

            vkCmdEndRenderPass(cmd);
            check(vkEndCommandBuffer(cmd), "vkEndCommandBuffer");
        }
    }

    private void recreateSwapchain() {
        vkDeviceWaitIdle(device);
        cleanupSwapchain();
        createSwapchain();
        createRenderPass();
        createGraphicsPipeline();
        createFramebuffers();
        if (world != null) {
            for (int i = 0; i < world.x.length; i++) {
                world.x[i] = Math.max(0.0f, Math.min(swapchainWidth, world.x[i]));
                world.y[i] = Math.max(-16.0f, Math.min(swapchainHeight + 8.0f, world.y[i]));
            }
        }
    }

    private void cleanupSwapchain() {
        for (long framebuffer : framebuffers) {
            vkDestroyFramebuffer(device, framebuffer, null);
        }
        framebuffers = new long[0];

        if (graphicsPipeline != VK_NULL_HANDLE) {
            vkDestroyPipeline(device, graphicsPipeline, null);
            graphicsPipeline = VK_NULL_HANDLE;
        }
        if (pipelineLayout != VK_NULL_HANDLE) {
            vkDestroyPipelineLayout(device, pipelineLayout, null);
            pipelineLayout = VK_NULL_HANDLE;
        }
        if (renderPass != VK_NULL_HANDLE) {
            vkDestroyRenderPass(device, renderPass, null);
            renderPass = VK_NULL_HANDLE;
        }

        for (long imageView : swapchainImageViews) {
            vkDestroyImageView(device, imageView, null);
        }
        swapchainImageViews = new long[0];
        swapchainImages = new long[0];

        if (swapchain != VK_NULL_HANDLE) {
            vkDestroySwapchainKHR(device, swapchain, null);
            swapchain = VK_NULL_HANDLE;
        }
    }

    private void cleanup() {
        if (device != null) {
            vkDeviceWaitIdle(device);
        }

        if (instanceBuffer != null) {
            vkUnmapMemory(device, instanceBuffer.memory);
            vkDestroyBuffer(device, instanceBuffer.buffer, null);
            vkFreeMemory(device, instanceBuffer.memory, null);
            instanceBuffer = null;
        }

        if (vertexBuffer != null) {
            vkDestroyBuffer(device, vertexBuffer.buffer, null);
            vkFreeMemory(device, vertexBuffer.memory, null);
            vertexBuffer = null;
        }

        if (commandBuffer != null && commandPool != VK_NULL_HANDLE) {
            vkFreeCommandBuffers(device, commandPool, commandBuffer);
            commandBuffer = null;
        }
        if (commandPool != VK_NULL_HANDLE) {
            vkDestroyCommandPool(device, commandPool, null);
            commandPool = VK_NULL_HANDLE;
        }

        if (imageAvailableSemaphore != VK_NULL_HANDLE) {
            vkDestroySemaphore(device, imageAvailableSemaphore, null);
            imageAvailableSemaphore = VK_NULL_HANDLE;
        }
        if (renderFinishedSemaphore != VK_NULL_HANDLE) {
            vkDestroySemaphore(device, renderFinishedSemaphore, null);
            renderFinishedSemaphore = VK_NULL_HANDLE;
        }
        if (inFlightFence != VK_NULL_HANDLE) {
            vkDestroyFence(device, inFlightFence, null);
            inFlightFence = VK_NULL_HANDLE;
        }

        cleanupSwapchain();

        if (surface != VK_NULL_HANDLE) {
            vkDestroySurfaceKHR(instance, surface, null);
            surface = VK_NULL_HANDLE;
        }

        if (device != null) {
            vkDestroyDevice(device, null);
            device = null;
        }
        if (instance != null) {
            vkDestroyInstance(instance, null);
            instance = null;
        }

        if (window != NULL) {
            glfwDestroyWindow(window);
            window = NULL;
        }
        glfwTerminate();

        if (errorCallback != null) {
            errorCallback.free();
            errorCallback = null;
        }
    }

    private static void writeCsv(Config cfg, Stats stats) throws IOException {
        String fileName = "vulkan_" + LocalDateTime.now().format(TS) + ".csv";
        Path output = Path.of("results", fileName);
        Files.createDirectories(output.getParent());
        StringBuilder sb = new StringBuilder();
        sb.append("api,scenario,squares,warmup_s,measure_s,avg_ms,min_ms,max_ms,p95_ms,p99_ms,avg_fps,frames\n");
        sb.append("Vulkan")
                .append(',').append(cfg.scenario)
                .append(',').append(cfg.squares)
                .append(',').append(cfg.warmupSeconds)
                .append(',').append(cfg.measureSeconds)
                .append(',').append(format(stats.avgMs()))
                .append(',').append(format(stats.minMs()))
                .append(',').append(format(stats.maxMs()))
                .append(',').append(format(stats.percentile(95.0)))
                .append(',').append(format(stats.percentile(99.0)))
                .append(',').append(format(stats.avgMs() > 0.0 ? 1000.0 / stats.avgMs() : 0.0))
                .append(',').append(stats.frames())
                .append('\n');
        Files.writeString(output, sb.toString());
    }

    private static String format(double v) {
        return String.format(Locale.ROOT, "%.4f", v);
    }

    private static void check(int result, String call) {
        if (result != VK_SUCCESS) {
            throw new IllegalStateException(call + " failed, code=" + result);
        }
    }

    private static final class Config {
        int width = 1280;
        int height = 720;
        int squares = 15000;
        int warmupSeconds = 5;
        int measureSeconds = 20;
        boolean vsync = false;
        float squareSize = 6.0f;
        String scenario = "instanced"; // "instanced" nebo "multi_draw"

        static Config fromArgs(String[] args) {
            Config c = new Config();
            for (String arg : args) {
                if (arg.startsWith("--width=")) c.width = Integer.parseInt(arg.substring(8));
                else if (arg.startsWith("--height=")) c.height = Integer.parseInt(arg.substring(9));
                else if (arg.startsWith("--squares=")) c.squares = Integer.parseInt(arg.substring(10));
                else if (arg.startsWith("--warmup=")) c.warmupSeconds = Integer.parseInt(arg.substring(9));
                else if (arg.startsWith("--measure=")) c.measureSeconds = Integer.parseInt(arg.substring(10));
                else if (arg.startsWith("--squareSize=")) c.squareSize = Float.parseFloat(arg.substring(13));
                else if (arg.equals("--vsync")) c.vsync = true;
                else if (arg.startsWith("--scenario=")) {
                    String s = arg.substring(11);
                    if (!s.equals("instanced") && !s.equals("multi_draw")) {
                        throw new IllegalArgumentException("Neznamy scenar: '" + s + "'. Povolene hodnoty: instanced, multi_draw");
                    }
                    c.scenario = s;
                }
            }
            return c;
        }
    }

    private static final class World {
        final float[] x;
        final float[] y;
        final float[] speed;

        World(int count, int width, int height) {
            x = new float[count];
            y = new float[count];
            speed = new float[count];
            Random random = new Random(42L);
            for (int i = 0; i < count; i++) {
                x[i] = random.nextFloat() * width;
                y[i] = random.nextFloat() * height;
                speed[i] = 40.0f + random.nextFloat() * 260.0f;
            }
        }

        void update(float dt, int width, int height) {
            for (int i = 0; i < y.length; i++) {
                y[i] -= speed[i] * dt;
                if (y[i] < -16.0f) {
                    y[i] = height + 8.0f;
                }
                if (x[i] < -16.0f || x[i] > width + 16.0f) {
                    x[i] = Math.max(0.0f, Math.min(width, x[i]));
                }
            }
        }
    }

    private static final class Stats {
        private double[] frameMs = new double[16_384];
        private int size = 0;

        void add(double valueMs) {
            if (size == frameMs.length) {
                frameMs = Arrays.copyOf(frameMs, frameMs.length * 2);
            }
            frameMs[size++] = valueMs;
        }

        double avgMs() {
            double sum = 0.0;
            for (int i = 0; i < size; i++) sum += frameMs[i];
            return size == 0 ? 0.0 : sum / size;
        }

        double minMs() {
            double m = Double.POSITIVE_INFINITY;
            for (int i = 0; i < size; i++) m = Math.min(m, frameMs[i]);
            return size == 0 ? 0.0 : m;
        }

        double maxMs() {
            double m = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < size; i++) m = Math.max(m, frameMs[i]);
            return size == 0 ? 0.0 : m;
        }

        double percentile(double p) {
            if (size == 0) return 0.0;
            double[] copy = Arrays.copyOf(frameMs, size);
            Arrays.sort(copy);
            int idx = (int) Math.ceil((p / 100.0) * copy.length) - 1;
            idx = Math.max(0, Math.min(copy.length - 1, idx));
            return copy[idx];
        }

        int frames() {
            return size;
        }
    }

    private static final class QueueFamilyIndices {
        int graphicsFamily = -1;
        int presentFamily = -1;

        boolean isComplete() {
            return graphicsFamily >= 0 && presentFamily >= 0;
        }
    }

    private static final class BufferAllocation {
        final long buffer;
        final long memory;
        final long size;

        BufferAllocation(long buffer, long memory, long size) {
            this.buffer = buffer;
            this.memory = memory;
            this.size = size;
        }
    }
}
